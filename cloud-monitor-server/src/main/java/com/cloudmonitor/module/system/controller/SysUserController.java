package com.cloudmonitor.module.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cloudmonitor.common.base.R;
import com.cloudmonitor.module.system.entity.SysUser;
import com.cloudmonitor.module.system.service.SysUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/system/user")
public class SysUserController {

    private final SysUserService userService;

    public SysUserController(SysUserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<IPage<SysUser>> list(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size,
                                  @RequestParam(required = false) String keyword) {
        return R.ok(userService.pageUsers(page, size, keyword));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> create(@RequestBody SysUser user) {
        userService.createUser(user);
        return R.ok();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> update(@RequestBody SysUser user) {
        userService.updateUser(user);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public R<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return R.ok();
    }
}
