package com.cloudmonitor.infrastructure.cloud;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@ConditionalOnProperty(name = "cloud.adapter", havingValue = "mock", matchIfMissing = true)
public class MockCloudAdapter implements CloudAdapter {

    private final Random random = new Random();

    @Override
    public Map<String, Object> getCpuMetrics(Long serverId) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("usage", 20 + random.nextDouble() * 60);
        metrics.put("allocation", 50 + random.nextDouble() * 35);
        metrics.put("cores", 64);
        return metrics;
    }

    @Override
    public Map<String, Object> getMemoryMetrics(Long serverId) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("usage", 30 + random.nextDouble() * 50);
        metrics.put("allocation", 45 + random.nextDouble() * 40);
        metrics.put("totalGb", 256.0);
        return metrics;
    }

    @Override
    public Map<String, Object> getStorageMetrics(Long serverId) {
        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("usage", 40 + random.nextDouble() * 40);
        metrics.put("totalGb", 2000.0);
        metrics.put("iopsRead", 500 + random.nextDouble() * 2500);
        metrics.put("iopsWrite", 200 + random.nextDouble() * 1200);
        metrics.put("latencyRead", 1 + random.nextDouble() * 8);
        metrics.put("latencyWrite", 2 + random.nextDouble() * 12);
        metrics.put("throughputRead", 50 + random.nextDouble() * 180);
        metrics.put("throughputWrite", 20 + random.nextDouble() * 90);
        return metrics;
    }

    @Override
    public Map<String, Object> getInstanceStatus(String instanceId) {
        String[] statuses = {"running", "stopped", "running", "running", "running"};
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("instanceId", instanceId);
        status.put("status", statuses[random.nextInt(statuses.length)]);
        return status;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
