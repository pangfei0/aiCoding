package com.cloudmonitor.module.operation.storage.controller;

import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.operation.storage.service.OpsStorageService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation/storage")
public class OpsStorageController {

    private final OpsStorageService storageService;

    public OpsStorageController(OpsStorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/overview")
    public R<?> overview() {
        return R.ok(storageService.getOverview());
    }

    @GetMapping("/history")
    public R<?> history(@RequestParam(required = false) Long poolId,
                        @RequestParam(defaultValue = "20") int limit) {
        return R.ok(storageService.getHistory(poolId, limit));
    }
}
