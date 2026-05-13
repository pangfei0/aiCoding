package com.cloudmonitor.module.monitor.collector.service;

import com.cloudmonitor.module.monitor.alert.service.MonAlertService;
import com.cloudmonitor.module.monitor.metric.entity.MonMetricSnapshot;
import com.cloudmonitor.module.monitor.metric.mapper.MonMetricSnapshotMapper;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.mapper.ResServerMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricCollectorService {

    private final ResServerMapper serverMapper;
    private final MonMetricSnapshotMapper snapshotMapper;
    private final MonAlertService alertService;
    private final SimpMessagingTemplate messagingTemplate;

    private final Random random = new Random();

    @Scheduled(fixedDelay = 30000) // every 30 seconds
    public void collectMetrics() {
        List<ResServer> servers = serverMapper.selectList(null);
        if (servers.isEmpty()) return;

        for (ResServer server : servers) {
            // Collect compute metrics
            List<MonMetricSnapshot> metrics = new ArrayList<>();

            double cpuUsage = 20 + random.nextDouble() * 60;
            double memUsage = 30 + random.nextDouble() * 50;
            double cpuAllocation = 55 + random.nextDouble() * 30;
            double memAllocation = 50 + random.nextDouble() * 30;

            metrics.add(buildMetric(server, "compute", "cpu_usage", cpuUsage, "%"));
            metrics.add(buildMetric(server, "compute", "cpu_allocation", cpuAllocation, "%"));
            metrics.add(buildMetric(server, "compute", "memory_usage", memUsage, "%"));
            metrics.add(buildMetric(server, "compute", "memory_allocation", memAllocation, "%"));

            // Collect storage metrics
            double storageUsage = 40 + random.nextDouble() * 40;
            double iopsRead = 500 + random.nextDouble() * 3000;
            double iopsWrite = 200 + random.nextDouble() * 1500;
            double latencyRead = 1 + random.nextDouble() * 10;
            double latencyWrite = 2 + random.nextDouble() * 15;
            double throughputRead = 50 + random.nextDouble() * 200;
            double throughputWrite = 20 + random.nextDouble() * 100;

            metrics.add(buildMetric(server, "storage", "storage_usage", storageUsage, "%"));
            metrics.add(buildMetric(server, "storage", "iops_read", iopsRead, "IOPS"));
            metrics.add(buildMetric(server, "storage", "iops_write", iopsWrite, "IOPS"));
            metrics.add(buildMetric(server, "storage", "latency_read", Math.round(latencyRead * 100.0) / 100.0, "ms"));
            metrics.add(buildMetric(server, "storage", "latency_write", Math.round(latencyWrite * 100.0) / 100.0, "ms"));
            metrics.add(buildMetric(server, "storage", "throughput_read", Math.round(throughputRead * 10.0) / 10.0, "MB/s"));
            metrics.add(buildMetric(server, "storage", "throughput_write", Math.round(throughputWrite * 10.0) / 10.0, "MB/s"));

            for (MonMetricSnapshot m : metrics) {
                snapshotMapper.insert(m);
            }

            // Check alert rules
            alertService.checkAndAlert(server.getId(), "server", "compute", "cpu_usage", cpuUsage);
            alertService.checkAndAlert(server.getId(), "server", "compute", "memory_usage", memUsage);
            alertService.checkAndAlert(server.getId(), "server", "storage", "storage_usage", storageUsage);

            // Push real-time data
            Map<String, Object> pushData = new LinkedHashMap<>();
            pushData.put("serverId", server.getId());
            pushData.put("serverName", server.getName());
            pushData.put("cpuUsage", Math.round(cpuUsage * 10.0) / 10.0);
            pushData.put("memoryUsage", Math.round(memUsage * 10.0) / 10.0);
            pushData.put("storageUsage", Math.round(storageUsage * 10.0) / 10.0);
            messagingTemplate.convertAndSend("/topic/metrics", pushData);
        }
        log.info("Collected metrics for {} servers at {}", servers.size(), LocalDateTime.now());
    }

    private MonMetricSnapshot buildMetric(ResServer server, String type, String key, double value, String unit) {
        MonMetricSnapshot m = new MonMetricSnapshot();
        m.setPoolId(server.getPoolId());
        m.setServerId(server.getId());
        m.setMetricType(type);
        m.setMetricKey(key);
        m.setMetricValue(value);
        m.setUnit(unit);
        m.setSnapshotTime(LocalDateTime.now());
        return m;
    }
}
