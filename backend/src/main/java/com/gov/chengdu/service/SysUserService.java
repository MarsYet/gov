package com.gov.chengdu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gov.chengdu.dto.LoginDTO;
import com.gov.chengdu.entity.SysUser;
import com.gov.chengdu.vo.UserVO;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {
    Map<String, Object> login(LoginDTO loginDTO);
    SysUser register(SysUser user);
    void logout(Long userId);
    UserVO currentUserInfo(Long userId);
    void updateProfile(Long userId, Map<String, Object> params);
    void changePassword(Long userId, String oldPassword, String newPassword);
    Page<UserVO> pageUsers(int page, int size, String keyword, Long districtId, Long deptId, String roleCode);
    void createUser(SysUser user);
    void updateUser(SysUser user);
    void resetPassword(Long userId, String newPassword);
    void toggleStatus(Long userId);
}
