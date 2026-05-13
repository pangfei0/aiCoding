package com.cloudmonitor.module.operation.instance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.operation.instance.entity.OpsInstance;
import com.cloudmonitor.module.operation.instance.mapper.OpsInstanceMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class OpsInstanceService extends ServiceImpl<OpsInstanceMapper, OpsInstance> {

    public IPage<OpsInstance> pageInstances(Integer page, Integer size, Long poolId, String status, String keyword) {
        LambdaQueryWrapper<OpsInstance> q = new LambdaQueryWrapper<>();
        if (poolId != null) q.eq(OpsInstance::getPoolId, poolId);
        if (StringUtils.hasText(status)) q.eq(OpsInstance::getStatus, status);
        if (StringUtils.hasText(keyword)) {
            q.and(w -> w.like(OpsInstance::getInstanceName, keyword)
                    .or().like(OpsInstance::getInstanceId, keyword));
        }
        q.orderByDesc(OpsInstance::getCreateTime);
        return page(new Page<>(page, size), q);
    }

    public Map<String, Object> getStats() {
        List<OpsInstance> all = list();
        Map<String, Long> statusCount = new LinkedHashMap<>();
        String[] statuses = {"creating", "running", "stopped", "stopping", "starting", "released"};
        for (String s : statuses) {
            statusCount.put(s, all.stream().filter(i -> s.equals(i.getStatus())).count());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total", all.size());
        result.put("statusCount", statusCount);
        return result;
    }
}
