package com.cloudmonitor.module.operation.instance.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.operation.instance.entity.OpsInstance;
import com.cloudmonitor.module.operation.instance.service.OpsInstanceService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/operation/instances")
public class OpsInstanceController {

    private final OpsInstanceService instanceService;

    public OpsInstanceController(OpsInstanceService instanceService) {
        this.instanceService = instanceService;
    }

    @GetMapping
    public R<IPage<OpsInstance>> list(@RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      @RequestParam(required = false) Long poolId,
                                      @RequestParam(required = false) String status,
                                      @RequestParam(required = false) String keyword) {
        return R.ok(instanceService.pageInstances(page, size, poolId, status, keyword));
    }

    @GetMapping("/stats")
    public R<?> stats() {
        return R.ok(instanceService.getStats());
    }

    @PostMapping
    public R<?> create(@RequestBody OpsInstance instance) {
        instanceService.save(instance);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody OpsInstance instance) {
        instanceService.updateById(instance);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        instanceService.removeById(id);
        return R.ok();
    }
}
