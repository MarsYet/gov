package com.gov.chengdu.controller;

import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.BizWorkorder;
import com.gov.chengdu.entity.SysUser;
import com.gov.chengdu.mapper.SysUserMapper;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin')")
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final SecurityUtil securityUtil;
    private final SysUserMapper sysUserMapper;

    // ============================================================
    // 权限辅助方法
    // ============================================================

    /**
     * 解析部门ID：dept_admin 只能查自己的部门
     */
    private Long resolveDeptId(Long requestedDeptId) {
        String roleCode = securityUtil.currentRoleCode();
        if ("dept_admin".equals(roleCode)) {
            SysUser user = sysUserMapper.selectById(securityUtil.currentUserId());
            Long ownDeptId = user != null ? user.getDeptId() : null;
            if (requestedDeptId == null) {
                return ownDeptId;
            }
            if (!requestedDeptId.equals(ownDeptId)) {
                return ownDeptId;
            }
        }
        return requestedDeptId;
    }

    /**
     * 解析区域ID：district_admin 只能查自己的区域
     */
    private Long resolveDistrictId(Long requestedDistrictId) {
        String roleCode = securityUtil.currentRoleCode();
        if ("district_admin".equals(roleCode)) {
            SysUser user = sysUserMapper.selectById(securityUtil.currentUserId());
            Long ownDistrictId = user != null ? user.getDistrictId() : null;
            if (requestedDistrictId == null) {
                return ownDistrictId;
            }
            if (!requestedDistrictId.equals(ownDistrictId)) {
                return ownDistrictId;
            }
        }
        return requestedDistrictId;
    }

    // ============================================================
    // 汇总统计
    // ============================================================

    @GetMapping("/dept/summary")
    public Result<Map<String, Object>> deptSummary(@RequestParam(required = false) Long deptId) {
        Long resolvedDeptId = resolveDeptId(deptId);
        if (resolvedDeptId == null) {
            return Result.fail("无法确定部门ID");
        }
        return Result.ok(statisticsService.getDeptSummary(resolvedDeptId));
    }

    @GetMapping("/district/summary")
    public Result<Map<String, Object>> districtSummary(@RequestParam(required = false) Long districtId) {
        Long resolvedDistrictId = resolveDistrictId(districtId);
        if (resolvedDistrictId == null) {
            return Result.fail("无法确定区域ID");
        }
        return Result.ok(statisticsService.getDistrictSummary(resolvedDistrictId));
    }

    // ============================================================
    // 列表统计
    // ============================================================

    @GetMapping("/dept/list")
    public Result<List<Map<String, Object>>> deptList() {
        return Result.ok(statisticsService.getDeptList());
    }

    @GetMapping("/district/list")
    public Result<List<Map<String, Object>>> districtList() {
        return Result.ok(statisticsService.getDistrictList());
    }

    // ============================================================
    // 状态分布
    // ============================================================

    @GetMapping("/dept/status")
    public Result<List<Map<String, Object>>> deptStatus(@RequestParam(required = false) Long deptId) {
        Long resolvedDeptId = resolveDeptId(deptId);
        if (resolvedDeptId == null) {
            return Result.fail("无法确定部门ID");
        }
        return Result.ok(statisticsService.getDeptStatusDistribution(resolvedDeptId));
    }

    @GetMapping("/district/status")
    public Result<List<Map<String, Object>>> districtStatus(@RequestParam(required = false) Long districtId) {
        Long resolvedDistrictId = resolveDistrictId(districtId);
        if (resolvedDistrictId == null) {
            return Result.fail("无法确定区域ID");
        }
        return Result.ok(statisticsService.getDistrictStatusDistribution(resolvedDistrictId));
    }

    // ============================================================
    // 评分分布
    // ============================================================

    @GetMapping("/dept/rating")
    public Result<List<Map<String, Object>>> deptRating(@RequestParam(required = false) Long deptId) {
        Long resolvedDeptId = resolveDeptId(deptId);
        if (resolvedDeptId == null) {
            return Result.fail("无法确定部门ID");
        }
        return Result.ok(statisticsService.getDeptRatingDistribution(resolvedDeptId));
    }

    @GetMapping("/district/rating")
    public Result<List<Map<String, Object>>> districtRating(@RequestParam(required = false) Long districtId) {
        Long resolvedDistrictId = resolveDistrictId(districtId);
        if (resolvedDistrictId == null) {
            return Result.fail("无法确定区域ID");
        }
        return Result.ok(statisticsService.getDistrictRatingDistribution(resolvedDistrictId));
    }

    // ============================================================
    // 月度趋势
    // ============================================================

    @GetMapping("/dept/monthly")
    public Result<List<Map<String, Object>>> deptMonthly(@RequestParam(required = false) Long deptId) {
        Long resolvedDeptId = resolveDeptId(deptId);
        if (resolvedDeptId == null) {
            return Result.fail("无法确定部门ID");
        }
        return Result.ok(statisticsService.getDeptMonthlyTrend(resolvedDeptId));
    }

    @GetMapping("/district/monthly")
    public Result<List<Map<String, Object>>> districtMonthly(@RequestParam(required = false) Long districtId) {
        Long resolvedDistrictId = resolveDistrictId(districtId);
        if (resolvedDistrictId == null) {
            return Result.fail("无法确定区域ID");
        }
        return Result.ok(statisticsService.getDistrictMonthlyTrend(resolvedDistrictId));
    }

    // ============================================================
    // 工单列表
    // ============================================================

    @GetMapping("/dept/orders")
    public Result<PageResult<BizWorkorder>> deptOrders(
            @RequestParam(required = false) Long deptId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long resolvedDeptId = resolveDeptId(deptId);
        if (resolvedDeptId == null) {
            return Result.fail("无法确定部门ID");
        }
        return Result.ok(statisticsService.getDeptWorkorderList(resolvedDeptId, page, pageSize));
    }

    @GetMapping("/district/orders")
    public Result<PageResult<BizWorkorder>> districtOrders(
            @RequestParam(required = false) Long districtId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long resolvedDistrictId = resolveDistrictId(districtId);
        if (resolvedDistrictId == null) {
            return Result.fail("无法确定区域ID");
        }
        return Result.ok(statisticsService.getDistrictWorkorderList(resolvedDistrictId, page, pageSize));
    }
}
