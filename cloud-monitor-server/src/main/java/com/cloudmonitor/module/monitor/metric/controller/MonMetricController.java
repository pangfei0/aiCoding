package com.cloudmonitor.module.monitor.metric.controller;

import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.monitor.metric.service.MonMetricService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/monitor/metrics")
public class MonMetricController {

    private final MonMetricService metricService;

    public MonMetricController(MonMetricService metricService) {
        this.metricService = metricService;
    }

    @GetMapping("/compute")
    public R<?> computeMetrics(@RequestParam(required = false) Long poolId,
                               @RequestParam(required = false) Long serverId,
                               @RequestParam(defaultValue = "1h") String timeRange) {
        return R.ok(metricService.getComputeMetrics(poolId, serverId, timeRange));
    }

    @GetMapping("/storage")
    public R<?> storageMetrics(@RequestParam(required = false) Long poolId,
                               @RequestParam(required = false) Long serverId,
                               @RequestParam(defaultValue = "1h") String timeRange) {
        return R.ok(metricService.getStorageMetrics(poolId, serverId, timeRange));
    }
}
