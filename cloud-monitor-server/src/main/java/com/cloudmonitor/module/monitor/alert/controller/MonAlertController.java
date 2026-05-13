package com.cloudmonitor.module.monitor.alert.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.monitor.alert.entity.MonAlertRecord;
import com.cloudmonitor.module.monitor.alert.entity.MonAlertRule;
import com.cloudmonitor.module.monitor.alert.service.MonAlertService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/monitor/alerts")
public class MonAlertController {

    private final MonAlertService alertService;

    public MonAlertController(MonAlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/rules")
    public R<IPage<MonAlertRule>> rules(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String keyword) {
        return R.ok(alertService.pageRules(page, size, keyword));
    }

    @PostMapping("/rules")
    public R<?> createRule(@RequestBody MonAlertRule rule) {
        alertService.save(rule);
        return R.ok();
    }

    @PutMapping("/rules")
    public R<?> updateRule(@RequestBody MonAlertRule rule) {
        alertService.updateById(rule);
        return R.ok();
    }

    @DeleteMapping("/rules/{id}")
    public R<?> deleteRule(@PathVariable Long id) {
        alertService.removeById(id);
        return R.ok();
    }

    @GetMapping("/records")
    public R<IPage<MonAlertRecord>> records(@RequestParam(defaultValue = "1") Integer page,
                                            @RequestParam(defaultValue = "10") Integer size,
                                            @RequestParam(required = false) String status) {
        return R.ok(alertService.pageRecords(page, size, status));
    }

    @PutMapping("/records/{id}/acknowledge")
    public R<?> acknowledge(@PathVariable Long id) {
        Object principal = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        String username = principal instanceof Long ? String.valueOf(principal) : "system";
        alertService.acknowledgeRecord(id, username);
        return R.ok();
    }

    @PutMapping("/records/{id}/resolve")
    public R<?> resolve(@PathVariable Long id) {
        MonAlertRecord record = new MonAlertRecord();
        record.setId(id);
        record.setStatus("resolved");
        alertService.resolveRecord(id);
        return R.ok();
    }
}
