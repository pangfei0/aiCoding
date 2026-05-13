package com.cloudmonitor.module.resource.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.resource.entity.ResServer;
import com.cloudmonitor.module.resource.service.ResServerService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resource/servers")
public class ResServerController {

    private final ResServerService serverService;

    public ResServerController(ResServerService serverService) {
        this.serverService = serverService;
    }

    @GetMapping
    public R<IPage<ResServer>> list(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size,
                                    @RequestParam(required = false) Long poolId,
                                    @RequestParam(required = false) String keyword) {
        return R.ok(serverService.pageServers(page, size, poolId, keyword));
    }

    @PostMapping
    public R<?> create(@RequestBody ResServer server) {
        serverService.save(server);
        return R.ok();
    }

    @PutMapping
    public R<?> update(@RequestBody ResServer server) {
        serverService.updateById(server);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        serverService.removeById(id);
        return R.ok();
    }
}
