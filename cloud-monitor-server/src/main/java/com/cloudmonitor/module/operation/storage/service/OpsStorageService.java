package com.cloudmonitor.module.operation.storage.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.operation.storage.entity.OpsStorageAllocation;
import com.cloudmonitor.module.operation.storage.mapper.OpsStorageAllocationMapper;
import com.cloudmonitor.module.resource.entity.ResResourcePool;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.mapper.ResResourcePoolMapper;
import com.cloudmonitor.module.resource.mapper.ResServerMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OpsStorageService extends ServiceImpl<OpsStorageAllocationMapper, OpsStorageAllocation> {

    private final ResResourcePoolMapper poolMapper;
    private final ResServerMapper serverMapper;

    public OpsStorageService(ResResourcePoolMapper poolMapper, ResServerMapper serverMapper) {
        this.poolMapper = poolMapper;
        this.serverMapper = serverMapper;
    }

    public Map<String, Object> getOverview() {
        List<ResResourcePool> pools = poolMapper.selectList(null);
        List<ResServer> servers = serverMapper.selectList(null);

        double totalSsd = 0, totalHdd = 0;
        for (ResServer s : servers) {
            double storage = s.getStorageGb() != null ? s.getStorageGb() : 0;
            // Simulate: 60% SSD, 40% HDD distribution
            totalSsd += storage * 0.6;
            totalHdd += storage * 0.4;
        }

        List<Map<String, Object>> poolDetails = new ArrayList<>();
        for (ResResourcePool pool : pools) {
            List<ResServer> poolServers = servers.stream()
                    .filter(s -> s.getPoolId().equals(pool.getId())).toList();
            double poolStorage = poolServers.stream().mapToDouble(s -> s.getStorageGb() != null ? s.getStorageGb() : 0).sum();
            double poolSsd = poolStorage * 0.6;
            double poolHdd = poolStorage * 0.4;
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("poolId", pool.getId());
            detail.put("poolName", pool.getName());
            detail.put("totalStorage", Math.round(poolStorage * 10.0) / 10.0);
            detail.put("ssdStorage", Math.round(poolSsd * 10.0) / 10.0);
            detail.put("hddStorage", Math.round(poolHdd * 10.0) / 10.0);
            detail.put("usedStorage", Math.round(poolStorage * 0.5 * 10.0) / 10.0);
            detail.put("usageRate", Math.round(50.0));
            poolDetails.add(detail);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalSsd", Math.round(totalSsd * 10.0) / 10.0);
        result.put("totalHdd", Math.round(totalHdd * 10.0) / 10.0);
        result.put("poolDetails", poolDetails);
        return result;
    }

    public List<OpsStorageAllocation> getHistory(Long poolId, int limit) {
        LambdaQueryWrapper<OpsStorageAllocation> q = new LambdaQueryWrapper<>();
        if (poolId != null) q.eq(OpsStorageAllocation::getPoolId, poolId);
        q.orderByDesc(OpsStorageAllocation::getSnapshotTime).last("LIMIT " + limit);
        return list(q);
    }
}
