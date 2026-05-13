package com.cloudmonitor.module.monitor.metric.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudmonitor.module.monitor.metric.entity.MonMetricSnapshot;
import com.cloudmonitor.module.monitor.metric.mapper.MonMetricSnapshotMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class MonMetricService extends ServiceImpl<MonMetricSnapshotMapper, MonMetricSnapshot> {

    public Map<String, Object> getComputeMetrics(Long poolId, Long serverId, String timeRange) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusHours(getHours(timeRange));

        LambdaQueryWrapper<MonMetricSnapshot> q = new LambdaQueryWrapper<>();
        q.eq(MonMetricSnapshot::getMetricType, "compute");
        if (poolId != null) q.eq(MonMetricSnapshot::getPoolId, poolId);
        if (serverId != null) q.eq(MonMetricSnapshot::getServerId, serverId);
        q.ge(MonMetricSnapshot::getSnapshotTime, startTime);
        q.orderByAsc(MonMetricSnapshot::getSnapshotTime);
        q.last("LIMIT 500");

        List<MonMetricSnapshot> snapshots = list(q);
        Map<String, List<Map<String, Object>>> series = new LinkedHashMap<>();
        for (MonMetricSnapshot s : snapshots) {
            series.computeIfAbsent(s.getMetricKey(), k -> new ArrayList<>())
                    .add(Map.of("time", s.getSnapshotTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                                "value", s.getMetricValue()));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("series", series);
        result.put("count", snapshots.size());
        return result;
    }

    public Map<String, Object> getStorageMetrics(Long poolId, Long serverId, String timeRange) {
        LocalDateTime endTime = LocalDateTime.now();
        LocalDateTime startTime = endTime.minusHours(getHours(timeRange));

        LambdaQueryWrapper<MonMetricSnapshot> q = new LambdaQueryWrapper<>();
        q.eq(MonMetricSnapshot::getMetricType, "storage");
        if (poolId != null) q.eq(MonMetricSnapshot::getPoolId, poolId);
        if (serverId != null) q.eq(MonMetricSnapshot::getServerId, serverId);
        q.ge(MonMetricSnapshot::getSnapshotTime, startTime);
        q.orderByAsc(MonMetricSnapshot::getSnapshotTime);
        q.last("LIMIT 500");

        List<MonMetricSnapshot> snapshots = list(q);
        Map<String, List<Map<String, Object>>> series = new LinkedHashMap<>();
        for (MonMetricSnapshot s : snapshots) {
            series.computeIfAbsent(s.getMetricKey(), k -> new ArrayList<>())
                    .add(Map.of("time", s.getSnapshotTime().format(DateTimeFormatter.ofPattern("HH:mm")),
                                "value", s.getMetricValue()));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("series", series);
        result.put("count", snapshots.size());
        return result;
    }

    private int getHours(String range) {
        return switch (range != null ? range : "1h") {
            case "6h" -> 6;
            case "24h" -> 24;
            case "7d" -> 168;
            default -> 1;
        };
    }
}
