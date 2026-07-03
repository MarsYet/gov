
package com.gov.chengdu.controller;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import com.gov.chengdu.annotation.OperationLog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.*;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.SysDeptService;
import com.gov.chengdu.service.SysDistrictService;
import com.gov.chengdu.service.SysUserService;
import com.gov.chengdu.vo.UserVO;
import com.gov.chengdu.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class SystemController {

    private final SysDeptService deptService;
    private final SysDistrictService districtService;
    private final SysUserService userService;
    private final SecurityUtil securityUtil;
    private final SysCategoryMapper categoryMapper;
    private final SysNoticeMapper noticeMapper;
    private final SysOperationLogMapper operationLogMapper;
    private final SysConfigMapper configMapper;
    private final SysNotificationMapper notificationMapper;
    private final SysLoginLogMapper loginLogMapper;
    private final SysRoleMapper roleMapper;

    // ============ 区管理 ============
    @GetMapping("/district/list")
    @Cacheable(value = "district", key = "'list'")
    public Result<List<SysDistrict>> districtList() {
        return Result.ok(districtService.activeDistricts());
    }

    @GetMapping("/district/all")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    @Cacheable(value = "district", key = "'all'")
    public Result<List<SysDistrict>> districtAll() {
        return Result.ok(districtService.list());
    }

    @OperationLog(module = "系统管理", action = "新增区划")
    @PostMapping("/district")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")@CacheEvict(value = "district", allEntries = true)

    public Result<String> createDistrict(@RequestBody SysDistrict district) {
        districtService.save(district);
        return Result.ok();
    }

    @OperationLog(module = "系统管理", action = "编辑区划")
    @PutMapping("/district")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")@CacheEvict(value = "district", allEntries = true)

    public Result<String> updateDistrict(@RequestBody SysDistrict district) {
        if (district == null || district.getId() == null) {
            return Result.fail("区划ID不能为空");
        }
        if (district.getDistrictName() == null || district.getDistrictName().trim().isEmpty()) {
            return Result.fail("区划名称不能为空");
        }
        try {
            districtService.updateById(district);
            return Result.ok("更新成功");
        } catch (Exception e) {
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    // ============ 部门管理 ============
    @GetMapping("/dept/list")
    @Cacheable(value = "dept", key = "'list:' + (#districtId != null ? #districtId : 'all')")
    public Result<List<SysDept>> deptList(@RequestParam(required = false) Long districtId) {
        return Result.ok(deptService.listByDistrict(districtId));
    }

    @OperationLog(module = "系统管理", action = "新增部门")
    @PostMapping("/dept")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    @CacheEvict(value = "dept", allEntries = true)
    public Result<String> createDept(@RequestBody SysDept dept) {
        deptService.createDept(dept);
        return Result.ok("新增成功");
    }

    @OperationLog(module = "系统管理", action = "编辑部门")
    @PutMapping("/dept")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")@CacheEvict(value = "dept", allEntries = true)

    public Result<String> updateDept(@RequestBody SysDept dept) {
        if (dept == null || dept.getId() == null) {
            return Result.fail("部门ID不能为空");
        }
        if (dept.getDeptName() == null || dept.getDeptName().trim().isEmpty()) {
            return Result.fail("部门名称不能为空");
        }
        try {
            deptService.updateDept(dept);
            return Result.ok("更新成功");
        } catch (Exception e) {
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    @OperationLog(module = "系统管理", action = "删除部门")
    @DeleteMapping("/dept/{id}")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")@CacheEvict(value = "dept", allEntries = true)

    public Result<String> deleteDept(@PathVariable Long id) {
        deptService.deleteDept(id);
        return Result.ok("删除成功");
    }

    // ============ 用户管理 ============
    @GetMapping("/user/list")
    public Result<PageResult<UserVO>> userList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String roleCode) {
        Page<UserVO> result = userService.pageUsers(page, size, keyword, districtId, deptId, roleCode);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }

    @GetMapping("/user/dept-staff/{deptId}")
    public Result<List<SysUser>> deptStaff(@PathVariable Long deptId) {
        List<SysUser> users = userService.lambdaQuery()
                .eq(SysUser::getDeptId, deptId)
                .eq(SysUser::getRoleCode, "staff")
                .eq(SysUser::getStatus, 1).list();
        users.forEach(u -> u.setPassword(null));
        return Result.ok(users);
    }

    @OperationLog(module = "系统管理", action = "新增用户")
    @PostMapping("/user")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    public Result<String> createUser(@RequestBody SysUser user) {
        userService.createUser(user);
        return Result.ok("新增成功");
    }

    @OperationLog(module = "系统管理", action = "编辑用户")
    @PutMapping("/user")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    public Result<String> updateUser(@RequestBody SysUser user) {
        if (user == null || user.getId() == null) {
            return Result.fail("用户ID不能为空");
        }
        try {
            userService.updateUser(user);
            return Result.ok("更新成功");
        } catch (Exception e) {
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    @OperationLog(module = "系统管理", action = "重置密码")
    @PutMapping("/user/reset-password/{id}")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    public Result<String> resetPassword(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String newPassword = params != null ? params.get("password") : null;
        userService.resetPassword(id, newPassword);
        return Result.ok("密码已重置");
    }

    @OperationLog(module = "系统管理", action = "启停用户")
    @PutMapping("/user/toggle-status/{id}")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    public Result<String> toggleStatus(@PathVariable Long id) {
        userService.toggleStatus(id);
        return Result.ok();
    }

    // ============ 事项分类 ============
    @GetMapping("/category/list")
    @Cacheable(value = "dept", key = "'categories'")
    public Result<List<SysCategory>> categoryList() {
        return Result.ok(categoryMapper.selectList(null));
    }

    @OperationLog(module = "系统管理", action = "新增分类")
    @PostMapping("/category")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<String> createCategory(@RequestBody SysCategory category) {
        categoryMapper.insert(category);
        return Result.ok();
    }

    @OperationLog(module = "系统管理", action = "编辑分类")
    @PutMapping("/category")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<String> updateCategory(@RequestBody SysCategory category) {
        categoryMapper.updateById(category);
        return Result.ok();
    }

    // ============ 区状态切换 ============
    @OperationLog(module = "系统管理", action = "启停区划")
    @PutMapping("/district/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")@CacheEvict(value = "district", allEntries = true)

    public Result<String> toggleDistrictStatus(@PathVariable Long id) {
        SysDistrict district = districtService.getById(id);
        if (district == null) return Result.fail("区不存在");
        district.setStatus(district.getStatus() == 1 ? 0 : 1);
        districtService.updateById(district);
        return Result.ok("状态已更新");
    }

    // ============ 公告管理 ============
    @GetMapping("/notice/list")
    public Result<PageResult<SysNotice>> noticeList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysNotice>();
        if (keyword != null && !keyword.isEmpty()) wrapper.like(SysNotice::getTitle, keyword);
        wrapper.orderByDesc(SysNotice::getCreateTime);
        Page<SysNotice> result = noticeMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }

    @OperationLog(module = "系统管理", action = "发布公告")
    @PostMapping("/notice")
    @PreAuthorize("hasAnyRole('city_admin','super_admin','district_admin')")
    public Result<String> createNotice(@RequestBody SysNotice notice) {
        notice.setPublisherId(securityUtil.currentUserId());
        notice.setStatus(notice.getStatus() != null ? notice.getStatus() : 1);
        noticeMapper.insert(notice);
        return Result.ok("发布成功");
    }

    @OperationLog(module = "系统管理", action = "编辑公告")
    @PutMapping("/notice")
    @PreAuthorize("hasAnyRole('city_admin','super_admin','district_admin')")
    public Result<String> updateNotice(@RequestBody SysNotice notice) {
        if (notice == null || notice.getId() == null) {
            return Result.fail("公告ID不能为空");
        }
        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            return Result.fail("公告标题不能为空");
        }
        try {
            noticeMapper.updateById(notice);
            return Result.ok("更新成功");
        } catch (Exception e) {
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    @OperationLog(module = "系统管理", action = "删除公告")
    @DeleteMapping("/notice/{id}")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<String> deleteNotice(@PathVariable Long id) {
        noticeMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    @OperationLog(module = "系统管理", action = "发布公告（发布）")
    @PutMapping("/notice/{id}/publish")
    @PreAuthorize("hasAnyRole('city_admin','super_admin','district_admin')")
    public Result<String> publishNotice(@PathVariable Long id) {
        SysNotice notice = noticeMapper.selectById(id);
        if (notice == null) return Result.fail("公告不存在");
        notice.setStatus(1);
        noticeMapper.updateById(notice);
        return Result.ok("发布成功");
    }

    // ============ 系统配置 ============
    @GetMapping("/config/list")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<List<SysConfig>> configList() {
        return Result.ok(configMapper.selectList(null));
    }

    @PutMapping("/config")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<String> updateConfig(@RequestBody SysConfig config) {
        configMapper.updateById(config);
        return Result.ok();
    }

    // ============ 消息通知 ============
    @GetMapping("/notification/list")
    public Result<List<SysNotification>> notificationList() {
        return Result.ok(notificationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, securityUtil.currentUserId())
                        .orderByDesc(SysNotification::getCreateTime).last("limit 20")));
    }

    @GetMapping("/notification/unread-count")
    public Result<Long> unreadCount() {
        return Result.ok(notificationMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, securityUtil.currentUserId())
                        .eq(SysNotification::getIsRead, 0)));
    }

    @PutMapping("/notification/read/{id}")
    public Result<String> markRead(@PathVariable Long id) {
        SysNotification n = notificationMapper.selectById(id);
        if (n != null) { n.setIsRead(1); notificationMapper.updateById(n); }
        return Result.ok();
    }

    @PutMapping("/notification/read-all")
    public Result<String> markAllRead() {
        notificationMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, securityUtil.currentUserId())
                        .eq(SysNotification::getIsRead, 0)).forEach(n -> {
            n.setIsRead(1);
            notificationMapper.updateById(n);
        });
        return Result.ok();
    }

    // ============ 角色管理 ============
    @GetMapping("/role/list")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<List<SysRole>> roleList() {
        return Result.ok(roleMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysRole>()
                        .orderByAsc(SysRole::getSortOrder)));
    }

    @OperationLog(module = "系统管理", action = "编辑角色")
    @PutMapping("/role")
    @PreAuthorize("hasAnyRole('super_admin')")
    public Result<String> updateRole(@RequestBody SysRole role) {
        if (role == null || role.getId() == null) {
            return Result.fail("角色ID不能为空");
        }
        try {
            roleMapper.updateById(role);
            return Result.ok("更新成功");
        } catch (Exception e) {
            return Result.fail("更新失败：" + e.getMessage());
        }
    }

    // ============ 操作日志 ============
    @GetMapping("/operation-log")
    @PreAuthorize("hasAnyRole('city_admin','super_admin')")
    public Result<PageResult<SysOperationLog>> operationLog(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysOperationLog>()
                .orderByDesc(SysOperationLog::getCreateTime);
        Page<SysOperationLog> result = operationLogMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }
}
