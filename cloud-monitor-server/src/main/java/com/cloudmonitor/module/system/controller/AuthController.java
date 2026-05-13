package com.cloudmonitor.module.system.controller;

import com.cloudmonitor.common.base.R;
import com.cloudmonitor.common.exception.BusinessException;
import com.cloudmonitor.common.security.JwtUtil;
import com.cloudmonitor.module.system.dto.LoginRequest;
import com.cloudmonitor.module.system.dto.LoginResponse;
import com.cloudmonitor.module.system.entity.SysUser;
import com.cloudmonitor.module.system.service.SysMenuService;
import com.cloudmonitor.module.system.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SysUserService userService;
    private final SysMenuService menuService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(SysUserService userService, SysMenuService menuService,
                          PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.menuService = menuService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        SysUser user = userService.getByUsername(req.getUsername());
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return R.ok(new LoginResponse(token, user.getId(), user.getUsername(),
                user.getNickname(), menuService.getMenuTree()));
    }

    @GetMapping("/info")
    public R<LoginResponse> info() {
        Long userId = getCurrentUserId();
        SysUser user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return R.ok(new LoginResponse(token, user.getId(), user.getUsername(),
                user.getNickname(), menuService.getMenuTree()));
    }

    private Long getCurrentUserId() {
        return (Long) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
    }
}
