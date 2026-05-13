package com.cloudmonitor.module.operation.compute.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.operation.compute.entity.OpsComputeAllocation;
import com.cloudmonitor.module.operation.compute.mapper.OpsComputeAllocationMapper;
import com.cloudmonitor.module.resource.entity.ResResourcePool;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.mapper.ResResourcePoolMapper;
import com.cloudmonitor.module.resource.mapper.ResServerMapper;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OpsComputeService extends ServiceImpl<OpsComputeAllocationMapper, OpsComputeAllocation> {

    private final ResResourcePoolMapper poolMapper;
    private final ResServerMapper serverMapper;

    public OpsComputeService(ResResourcePoolMapper poolMapper, ResServerMapper serverMapper) {
        this.poolMapper = poolMapper;
        this.serverMapper = serverMapper;
    }

    public Map<String, Object> getOverview() {
        List<ResResourcePool> pools = poolMapper.selectList(null);
        List<ResServer> servers = serverMapper.selectList(null);

        int totalCpu = servers.stream().mapToInt(s -> s.getCpuCores() != null ? s.getCpuCores() : 0).sum();
        double totalMem = servers.stream().mapToDouble(s -> s.getMemoryGb() != null ? s.getMemoryGb() : 0).sum();

        // Simulate allocated values (from snapshots or instance aggregation)
        int allocatedCpu = (int)(totalCpu * 0.65);
        double allocatedMem = totalMem * 0.58;

        List<Map<String, Object>> poolDetails = new ArrayList<>();
        for (ResResourcePool pool : pools) {
            List<ResServer> poolServers = servers.stream()
                    .filter(s -> s.getPoolId().equals(pool.getId())).toList();
            int poolCpu = poolServers.stream().mapToInt(s -> s.getCpuCores() != null ? s.getCpuCores() : 0).sum();
            double poolMem = poolServers.stream().mapToDouble(s -> s.getMemoryGb() != null ? s.getMemoryGb() : 0).sum();
            Map<String, Object> detail = new LinkedHashMap<>();
            detail.put("poolId", pool.getId());
            detail.put("poolName", pool.getName());
            detail.put("serverCount", poolServers.size());
            detail.put("cpuTotal", poolCpu);
            detail.put("cpuAllocated", (int)(poolCpu * 0.6 + Math.random() * poolCpu * 0.2));
            detail.put("memoryTotal", Math.round(poolMem * 10.0) / 10.0);
            detail.put("memoryAllocated", Math.round(poolMem * 0.55 * 10.0) / 10.0);
            poolDetails.add(detail);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalCpu", totalCpu);
        result.put("allocatedCpu", allocatedCpu);
        result.put("cpuAllocationRate", totalCpu > 0 ? Math.round(allocatedCpu * 1000.0 / totalCpu) / 10.0 : 0);
        result.put("totalMemory", Math.round(totalMem * 10.0) / 10.0);
        result.put("allocatedMemory", Math.round(allocatedMem * 10.0) / 10.0);
        result.put("memoryAllocationRate", totalMem > 0 ? Math.round(allocatedMem * 1000.0 / totalMem) / 10.0 : 0);
        result.put("poolDetails", poolDetails);
        return result;
    }

    public List<OpsComputeAllocation> getHistory(Long poolId, int limit) {
        LambdaQueryWrapper<OpsComputeAllocation> q = new LambdaQueryWrapper<>();
        if (poolId != null) q.eq(OpsComputeAllocation::getPoolId, poolId);
        q.orderByDesc(OpsComputeAllocation::getSnapshotTime).last("LIMIT " + limit);
        return list(q);
    }
}
