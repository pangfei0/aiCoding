package com.cloudmonitor.infrastructure.cloud;

import java.util.Map;

public interface CloudAdapter {

    Map<String, Object> getCpuMetrics(Long serverId);

    Map<String, Object> getMemoryMetrics(Long serverId);

    Map<String, Object> getStorageMetrics(Long serverId);

    Map<String, Object> getInstanceStatus(String instanceId);

    boolean isAvailable();
}
