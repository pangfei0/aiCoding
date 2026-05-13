package com.cloudmonitor.module.operation.compute.controller;

import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.operation.compute.service.OpsComputeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation/compute")
public class OpsComputeController {

    private final OpsComputeService computeService;

    public OpsComputeController(OpsComputeService computeService) {
        this.computeService = computeService;
    }

    @GetMapping("/overview")
    public R<?> overview() {
        return R.ok(computeService.getOverview());
    }

    @GetMapping("/history")
    public R<?> history(@RequestParam(required = false) Long poolId,
                        @RequestParam(defaultValue = "20") int limit) {
        return R.ok(computeService.getHistory(poolId, limit));
    }
}
