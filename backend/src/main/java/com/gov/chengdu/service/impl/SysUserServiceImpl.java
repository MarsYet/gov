package com.gov.chengdu.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.common.enums.RoleCode;
import com.gov.chengdu.dto.LoginDTO;
import com.gov.chengdu.entity.*;
import com.gov.chengdu.mapper.*;
import com.gov.chengdu.security.JwtUtil;
import com.gov.chengdu.service.SysUserService;
import com.gov.chengdu.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final SysLoginLogMapper loginLogMapper;
    private final SysUserMapper sysUserMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysDistrictMapper sysDistrictMapper;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        // 验证码校验（必填）
        if (loginDTO.getCaptchaKey() == null || loginDTO.getCaptchaKey().isEmpty()) {
            throw new RuntimeException("验证码不能为空");
        }
        String cachedCode = stringRedisTemplate.opsForValue().get("captcha:" + loginDTO.getCaptchaKey());
        if (cachedCode == null) {
            throw new RuntimeException("验证码已过期，请刷新");
        }
        if (loginDTO.getCaptcha() == null || !cachedCode.equalsIgnoreCase(loginDTO.getCaptcha())) {
            throw new RuntimeException("验证码错误");
        }
        stringRedisTemplate.delete("captcha:" + loginDTO.getCaptchaKey());

        SysUser user = lambdaQuery().eq(SysUser::getUsername, loginDTO.getUsername()).one();
        if (user == null) {
            throw new RuntimeException("账号或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被停用，请联系管理员");
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            recordLoginLog(loginDTO.getUsername(), user.getRealName(), 0, "密码错误");
            throw new RuntimeException("账号或密码错误");
        }

        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleCode(), user.getRealName());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        String redisKey = "token:" + user.getId();
        Map<String, Object> sessionData = new HashMap<>();
        sessionData.put("userId", user.getId());
        sessionData.put("username", user.getUsername());
        sessionData.put("roleCode", user.getRoleCode());
        redisTemplate.opsForValue().set(redisKey, sessionData, 24, TimeUnit.HOURS);

        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        recordLoginLog(loginDTO.getUsername(), user.getRealName(), 1, "登录成功");

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("roleCode", user.getRoleCode());
        result.put("avatar", user.getAvatar());
        result.put("districtId", user.getDistrictId());
        result.put("districtName", user.getDistrictName());
        result.put("deptId", user.getDeptId());
        result.put("deptName", user.getDeptName());
        return result;
    }

    @Override
    @Transactional
    public SysUser register(SysUser user) {
        // 手机号必填
        if (user.getPhone() == null || user.getPhone().isEmpty()) {
            throw new RuntimeException("手机号不能为空");
        }
        if (!user.getPhone().matches("^1[3-9]\\d{9}$")) {
            throw new RuntimeException("手机号格式不正确");
        }
        // 账号唯一性检查
        SysUser exist = lambdaQuery().eq(SysUser::getUsername, user.getUsername()).one();
        if (exist != null) {
            throw new RuntimeException("账号已存在");
        }
        // 手机号唯一性检查
        exist = lambdaQuery().eq(SysUser::getPhone, user.getPhone()).one();
        if (exist != null) {
            throw new RuntimeException("该手机号已被注册");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRoleCode(RoleCode.CITIZEN.getCode());
        user.setStatus(1);
        save(user);
        return user;
    }

    @Override
    public void logout(Long userId) {
        redisTemplate.delete("token:" + userId);
    }

    @Override
    public UserVO currentUserInfo(Long userId) {
        SysUser user = getById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        vo.setRoleName(getRoleName(user.getRoleCode()));
        return vo;
    }

    @Override
    public void updateProfile(Long userId, Map<String, Object> params) {
        SysUser user = getById(userId);
        if (params.containsKey("phone")) user.setPhone((String) params.get("phone"));
        if (params.containsKey("email")) user.setEmail((String) params.get("email"));
        if (params.containsKey("avatar")) user.setAvatar((String) params.get("avatar"));
        updateById(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = getById(userId);
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    @Override
    public Page<UserVO> pageUsers(int page, int size, String keyword, Long districtId, Long deptId, String roleCode) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getRealName, keyword).or().like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (districtId != null) wrapper.eq(SysUser::getDistrictId, districtId);
        if (deptId != null) wrapper.eq(SysUser::getDeptId, deptId);
        if (StringUtils.hasText(roleCode)) wrapper.eq(SysUser::getRoleCode, roleCode);
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> userPage = page(new Page<>(page, size), wrapper);
        Page<UserVO> voPage = new Page<>(page, size, userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream().map(u -> {
            UserVO vo = new UserVO();
            BeanUtil.copyProperties(u, vo);
            vo.setRoleName(getRoleName(u.getRoleCode()));
            return vo;
        }).toList();
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional
    public void createUser(SysUser user) {
        SysUser exist = lambdaQuery().eq(SysUser::getUsername, user.getUsername()).one();
        if (exist != null) throw new RuntimeException("账号已存在");
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode("123456"));
        } else {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getStatus() == null) user.setStatus(1);
        save(user);
    }

    @Override
    public void updateUser(SysUser user) {
        SysUser dbUser = getById(user.getId());
        if (dbUser == null) throw new RuntimeException("用户不存在");
        if (StringUtils.hasText(user.getPhone())) dbUser.setPhone(user.getPhone());
        if (StringUtils.hasText(user.getEmail())) dbUser.setEmail(user.getEmail());
        if (StringUtils.hasText(user.getRealName())) dbUser.setRealName(user.getRealName());
        if (StringUtils.hasText(user.getPosition())) dbUser.setPosition(user.getPosition());
        if (user.getDeptId() != null) dbUser.setDeptId(user.getDeptId());
        if (StringUtils.hasText(user.getDeptName())) dbUser.setDeptName(user.getDeptName());
        updateById(dbUser);
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        SysUser user = getById(userId);
        user.setPassword(passwordEncoder.encode(newPassword != null ? newPassword : "123456"));
        updateById(user);
    }

    @Override
    public void toggleStatus(Long userId) {
        SysUser user = getById(userId);
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        updateById(user);
    }

    private void recordLoginLog(String username, String realName, int status, String message) {
        SysLoginLog log = new SysLoginLog();
        log.setUsername(username);
        log.setRealName(realName);
        log.setStatus(status);
        log.setMessage(message);
        log.setLoginTime(LocalDateTime.now());
        loginLogMapper.insert(log);
    }

    private String getRoleName(String roleCode) {
        return switch (roleCode) {
            case "super_admin" -> "超级管理员";
            case "city_admin" -> "市级管理员";
            case "district_admin" -> "区管理员";
            case "dept_admin" -> "部门管理员";
            case "staff" -> "部门工作人员";
            case "citizen" -> "市民";
            default -> roleCode;
        };
    }
    @Override
    public SysUser findByPhone(String phone) {
        return lambdaQuery().eq(SysUser::getPhone, phone).one();
    }

    @Override
    public Map<String, Object> loginByUser(SysUser user) {
        String accessToken = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleCode(), user.getRealName());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("roleCode", user.getRoleCode());
        result.put("phone", user.getPhone());
        result.put("avatar", user.getAvatar());
        result.put("districtId", user.getDistrictId());
        result.put("districtName", user.getDistrictName());
        result.put("deptId", user.getDeptId());
        result.put("deptName", user.getDeptName());
        return result;
    }

    @Override
    public void recordSmsLog(String phone, String code, String type, String ip) {
        // 使用JDBC直接插入，避免额外Mapper
        baseMapper.insertSmsLog(phone, code, type, ip);
    }

}
