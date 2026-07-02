package com.gov.chengdu.controller;

import com.gov.chengdu.annotation.OperationLog;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.dto.LoginDTO;
import com.gov.chengdu.entity.SysUser;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;
    private final SecurityUtil securityUtil;

    @OperationLog(module = "用户认证", action = "登录")
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            Map<String, Object> result = sysUserService.login(loginDTO);
            return Result.ok(result);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "用户认证", action = "注册")
    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody SysUser user) {
        try {
            SysUser u = sysUserService.register(user);
            u.setPassword(null);
            return Result.ok("注册成功", u);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "用户认证", action = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        Long userId = securityUtil.currentUserId();
        if (userId != null) sysUserService.logout(userId);
        return Result.ok();
    }

    @GetMapping("/userinfo")
    public Result<?> userinfo() {
        Long userId = securityUtil.currentUserId();
        if (userId == null) return Result.fail(401, "未登录");
        return Result.ok(sysUserService.currentUserInfo(userId));
    }
}
