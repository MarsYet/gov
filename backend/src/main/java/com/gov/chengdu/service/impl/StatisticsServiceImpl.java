package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.entity.BizWorkorder;
import com.gov.chengdu.entity.SysDept;
import com.gov.chengdu.entity.SysDistrict;
import com.gov.chengdu.entity.SysUser;
import com.gov.chengdu.mapper.BizWorkorderMapper;
import com.gov.chengdu.mapper.SysDeptMapper;
import com.gov.chengdu.mapper.SysDistrictMapper;
import com.gov.chengdu.mapper.SysUserMapper;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final BizWorkorderMapper workorderMapper;
    private final SysDeptMapper sysDeptMapper;
    private final SysDistrictMapper sysDistrictMapper;
    private final SysUserMapper sysUserMapper;
    private final SecurityUtil securityUtil;

    // ============================================================
    // 工具方法：获取当前用户的 deptId / districtId
    // ============================================================

    private Long getCurrentUserDeptId() {
        Long userId = securityUtil.currentUserId();
        if (userId == null) return null;
        SysUser user = sysUserMapper.selectById(userId);
        return user != null ? user.getDeptId() : null;
    }

    private Long getCurrentUserDistrictId() {
        Long userId = securityUtil.currentUserId();
        if (userId == null) return null;
        SysUser user = sysUserMapper.selectById(userId);
        return user != null ? user.getDistrictId() : null;
    }

    // ============================================================
    // 汇总统计（单部门/单区域）
    // ============================================================

    @Override
    public Map<String, Object> getDeptSummary(Long deptId) {
        SysDept dept = sysDeptMapper.selectById(deptId);
        Map<String, Object> stats = buildSummaryMap(deptId,
                dept != null ? dept.getDeptName() : null,
                "dept_id", deptId);
        return stats;
    }

    @Override
    public Map<String, Object> getDistrictSummary(Long districtId) {
        SysDistrict district = sysDistrictMapper.selectById(districtId);
        Map<String, Object> stats = buildSummaryMap(districtId,
                district != null ? district.getDistrictName() : null,
                "district_id", districtId);
        return stats;
    }

    /**
     * 通用汇总查询，使用 SQL GROUP BY + CASE WHEN 聚合
     */
    private Map<String, Object> buildSummaryMap(Long id, String name, String idColumn, Long idValue) {
        QueryWrapper<BizWorkorder> wrapper = new QueryWrapper<>();
        wrapper.select(
                "COUNT(*) AS totalOrders",
                "SUM(CASE WHEN status = '待受理' THEN 1 ELSE 0 END) AS pendingAssign",
                "SUM(CASE WHEN status IN ('受理中','审批中','待办结') THEN 1 ELSE 0 END) AS processing",
                "SUM(CASE WHEN status = '待办结' THEN 1 ELSE 0 END) AS pendingFeedback",
                "SUM(CASE WHEN status IN ('已办结','已完成') THEN 1 ELSE 0 END) AS completed",
                "SUM(CASE WHEN status = '已驳回' THEN 1 ELSE 0 END) AS rejected",
                "SUM(CASE WHEN status = '已退回' THEN 1 ELSE 0 END) AS returned",
                "SUM(CASE WHEN is_overdue = 1 THEN 1 ELSE 0 END) AS overdue",
                "ROUND(AVG(CASE WHEN rating IS NOT NULL THEN rating END), 2) AS avgRating",
                "COUNT(rating) AS ratingCount",
                "ROUND(SUM(CASE WHEN rating IS NOT NULL AND rating >= 4 THEN 1 ELSE 0 END) * 100.0 " +
                        "/ NULLIF(COUNT(rating), 0), 2) AS satisfactionRate",
                "ROUND(SUM(CASE WHEN status IN ('已办结','已完成') THEN 1 ELSE 0 END) * 100.0 " +
                        "/ NULLIF(COUNT(*), 0), 2) AS completionRate"
        ).eq(idColumn, idValue);
        List<Map<String, Object>> list = workorderMapper.selectMaps(wrapper);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", id);
        result.put("name", name);
        result.put("deptId", idColumn.equals("dept_id") ? id : null);
        result.put("districtId", idColumn.equals("district_id") ? id : null);
        result.put("deptName", idColumn.equals("dept_id") ? name : null);
        result.put("districtName", idColumn.equals("district_id") ? name : null);

        if (!list.isEmpty()) {
            Map<String, Object> row = list.get(0);
            long _to = toLong(row.get("totalOrders")); result.put("totalOrders", _to); result.put("total", _to);
            result.put("pendingAssign", toLong(row.get("pendingAssign")));
            result.put("processing", toLong(row.get("processing")));
            result.put("pendingFeedback", toLong(row.get("pendingFeedback")));
            result.put("completed", toLong(row.get("completed")));
            result.put("rejected", toLong(row.get("rejected")));
            result.put("returned", toLong(row.get("returned")));
            result.put("overdue", toLong(row.get("overdue")));
            result.put("satisfactionRate", toDouble(row.get("satisfactionRate")));
            result.put("completionRate", toDouble(row.get("completionRate")));
            result.put("avgRating", toDouble(row.get("avgRating")));
            result.put("ratingCount", toLong(row.get("ratingCount")));
        } else {
            result.put("totalOrders", 0L); result.put("total", 0L);
            result.put("pendingAssign", 0L);
            result.put("processing", 0L);
            result.put("pendingFeedback", 0L);
            result.put("completed", 0L);
            result.put("rejected", 0L);
            result.put("returned", 0L);
            result.put("overdue", 0L);
            result.put("satisfactionRate", 0.0);
            result.put("completionRate", 0.0);
            result.put("avgRating", 0.0);
            result.put("ratingCount", 0L);
        }
        return result;
    }

    // ============================================================
    // 列表统计（所有部门 / 所有区域）
    // ============================================================

    @Override
    public List<Map<String, Object>> getDeptList() {
        return workorderMapper.selectDeptStatistics();
    }

    @Override
    public List<Map<String, Object>> getDistrictList() {
        return workorderMapper.selectDistrictStatistics();
    }

    // ============================================================
    // 状态分布（饼图数据）
    // ============================================================

    @Override
    public List<Map<String, Object>> getDeptStatusDistribution(Long deptId) {
        return getStatusDistribution("dept_id", deptId);
    }

    @Override
    public List<Map<String, Object>> getDistrictStatusDistribution(Long districtId) {
        return getStatusDistribution("district_id", districtId);
    }

    private List<Map<String, Object>> getStatusDistribution(String idColumn, Long idValue) {
        QueryWrapper<BizWorkorder> wrapper = new QueryWrapper<>();
        wrapper.select("status", "COUNT(*) AS count")
                .eq(idColumn, idValue)
                .groupBy("status");
        List<Map<String, Object>> list = workorderMapper.selectMaps(wrapper);

        // 确保所有状态都有返回
        String[] allStatuses = {"待受理", "受理中", "审批中", "待办结", "已办结", "已驳回", "已退回", "已完成"};
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (String s : allStatuses) {
            countMap.put(s, 0L);
        }
        for (Map<String, Object> row : list) {
            String status = (String) row.get("status");
            if (status != null && countMap.containsKey(status)) {
                countMap.put(status, toLong(row.get("count")));
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        countMap.forEach((k, v) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("status", k);
            item.put("count", v);
            result.add(item);
        });
        return result;
    }

    // ============================================================
    // 评分分布（1-5星）
    // ============================================================

    @Override
    public List<Map<String, Object>> getDeptRatingDistribution(Long deptId) {
        return getRatingDistribution("dept_id", deptId);
    }

    @Override
    public List<Map<String, Object>> getDistrictRatingDistribution(Long districtId) {
        return getRatingDistribution("district_id", districtId);
    }

    private List<Map<String, Object>> getRatingDistribution(String idColumn, Long idValue) {
        QueryWrapper<BizWorkorder> wrapper = new QueryWrapper<>();
        wrapper.select("rating", "COUNT(*) AS count")
                .eq(idColumn, idValue)
                .isNotNull("rating")
                .groupBy("rating");
        List<Map<String, Object>> list = workorderMapper.selectMaps(wrapper);

        Map<Integer, Long> countMap = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            countMap.put(i, 0L);
        }
        for (Map<String, Object> row : list) {
            Object r = row.get("rating");
            if (r != null) {
                int rating = ((Number) r).intValue();
                if (rating >= 1 && rating <= 5) {
                    countMap.put(rating, toLong(row.get("count")));
                }
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        countMap.forEach((k, v) -> {
            Map<String, Object> item = new HashMap<>();
            item.put("rating", k);
            item.put("count", v);
            result.add(item);
        });
        return result;
    }

    // ============================================================
    // 月度趋势（近6个月）
    // ============================================================

    @Override
    public List<Map<String, Object>> getDeptMonthlyTrend(Long deptId) {
        return getMonthlyTrend("dept_id", deptId);
    }

    @Override
    public List<Map<String, Object>> getDistrictMonthlyTrend(Long districtId) {
        return getMonthlyTrend("district_id", districtId);
    }

    private List<Map<String, Object>> getMonthlyTrend(String idColumn, Long idValue) {
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6).withDayOfMonth(1);
        String sixMonthsAgoStr = sixMonthsAgo.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        QueryWrapper<BizWorkorder> wrapper = new QueryWrapper<>();
        wrapper.select("DATE_FORMAT(create_time, '%Y-%m') AS month", "COUNT(*) AS count")
                .eq(idColumn, idValue)
                .ge("create_time", sixMonthsAgoStr)
                .groupBy("DATE_FORMAT(create_time, '%Y-%m')")
                .orderByAsc("month");
        List<Map<String, Object>> dbRows = workorderMapper.selectMaps(wrapper);

        // 构建查询结果 map
        Map<String, Long> dataMap = new LinkedHashMap<>();
        for (Map<String, Object> row : dbRows) {
            String month = (String) row.get("month");
            if (month != null) {
                dataMap.put(month, toLong(row.get("count")));
            }
        }

        // 补齐缺失月份为 0
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            String month = LocalDate.now().minusMonths(5 - i)
                    .format(DateTimeFormatter.ofPattern("yyyy-MM"));
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("count", dataMap.getOrDefault(month, 0L));
            result.add(item);
        }
        return result;
    }

    // ============================================================
    // 工单分页列表
    // ============================================================

    @Override
    public PageResult<BizWorkorder> getDeptWorkorderList(Long deptId, Integer page, Integer pageSize) {
        return getWorkorderList("dept_id", deptId, page, pageSize);
    }

    @Override
    public PageResult<BizWorkorder> getDistrictWorkorderList(Long districtId, Integer page, Integer pageSize) {
        return getWorkorderList("district_id", districtId, page, pageSize);
    }

    private PageResult<BizWorkorder> getWorkorderList(String idColumn, Long idValue, Integer page, Integer pageSize) {
        int p = page != null ? page : 1;
        int ps = pageSize != null ? pageSize : 10;

        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(idColumn.equals("dept_id") ? BizWorkorder::getDeptId : BizWorkorder::getDistrictId, idValue)
                .orderByDesc(BizWorkorder::getCreateTime)
                .select(BizWorkorder::getId, BizWorkorder::getOrderNo, BizWorkorder::getTitle,
                        BizWorkorder::getStatus, BizWorkorder::getSubmitterName,
                        BizWorkorder::getCreateTime, BizWorkorder::getRating);

        Page<BizWorkorder> pageResult = workorderMapper.selectPage(new Page<>(p, ps), wrapper);
        return PageResult.of(pageResult.getTotal(), pageResult.getRecords()).page(p, ps);
    }

    // ============================================================
    // 辅助方法
    // ============================================================

    private long toLong(Object val) {
        if (val == null) return 0L;
        if (val instanceof Number) return ((Number) val).longValue();
        return Long.parseLong(val.toString());
    }

    private double toDouble(Object val) {
        if (val == null) return 0.0;
        if (val instanceof Number) return ((Number) val).doubleValue();
        return Double.parseDouble(val.toString());
    }
}
