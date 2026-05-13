package com.cloudmonitor.module.resource.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.resource.entity.ResResourcePool;
import com.cloudmonitor.module.resource.service.ResResourcePoolService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resource/pools")
public class ResResourcePoolController {

    private final ResResourcePoolService poolService;

    public ResResourcePoolController(ResResourcePoolService poolService) {
        this.poolService = poolService;
    }

    @GetMapping
    public R<IPage<ResResourcePool>> list(@RequestParam(defaultValue = "1") Integer page,
                                          @RequestParam(defaultValue = "10") Integer size,
                                          @RequestParam(required = false) String keyword) {
        return R.ok(poolService.pagePools(page, size, keyword));
    }

    @GetMapping("all")
    public R<?> all() {
        return R.ok(poolService.list());
    }

    @PostMapping
    public R<?> create(@RequestBody ResResourcePool pool) {
        poolService.save(pool);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody ResResourcePool pool) {
        poolService.updateById(pool);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        poolService.deletePool(id);
        return R.ok();
    }
}
