package com.cloudmonitor.infrastructure.cloud;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@ConditionalOnProperty(name = "cloud.adapter", havingValue = "aliyun")
public class AliyunCloudAdapter implements CloudAdapter {

    @Override
    public Map<String, Object> getCpuMetrics(Long serverId) {
        return Map.of("usage", 0, "allocation", 0, "cores", 0);
    }

    @Override
    public Map<String, Object> getMemoryMetrics(Long serverId) {
        return Map.of("usage", 0, "allocation", 0, "totalGb", 0);
    }

    @Override
    public Map<String, Object> getStorageMetrics(Long serverId) {
        return Map.of("usage", 0, "totalGb", 0, "iopsRead", 0, "iopsWrite", 0);
    }

    @Override
    public Map<String, Object> getInstanceStatus(String instanceId) {
        return Map.of("instanceId", instanceId, "status", "unknown");
    }

    @Override
    public boolean isAvailable() {
        return false;
    }
}
