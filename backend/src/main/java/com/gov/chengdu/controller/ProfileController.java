package com.gov.chengdu.controller;

import com.gov.chengdu.annotation.OperationLog;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.SysUserService;
import com.gov.chengdu.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final SysUserService userService;
    private final SecurityUtil securityUtil;

    @GetMapping
    public Result<UserVO> profile() {
        return Result.ok(userService.currentUserInfo(securityUtil.currentUserId()));
    }

    @PutMapping
    public Result<String> updateProfile(@RequestBody Map<String, Object> params) {
        userService.updateProfile(securityUtil.currentUserId(), params);
        return Result.ok("更新成功");
    }

    @OperationLog(module = "个人中心", action = "修改密码")
    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> params) {
        userService.changePassword(securityUtil.currentUserId(),
                params.get("oldPassword"), params.get("newPassword"));
        return Result.ok("密码修改成功");
    }
}
