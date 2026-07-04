package com.gov.chengdu.service;

import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.entity.BizWorkorder;

import java.util.List;
import java.util.Map;

public interface StatisticsService {

    /** 单个部门的汇总统计 */
    Map<String, Object> getDeptSummary(Long deptId);

    /** 单个区域的汇总统计 */
    Map<String, Object> getDistrictSummary(Long districtId);

    /** 所有部门的统计列表，按 totalOrders 降序 */
    List<Map<String, Object>> getDeptList();

    /** 所有区域的统计列表，按 totalOrders 降序 */
    List<Map<String, Object>> getDistrictList();

    /** 部门工单状态分布（饼图数据） */
    List<Map<String, Object>> getDeptStatusDistribution(Long deptId);

    /** 区域工单状态分布（饼图数据） */
    List<Map<String, Object>> getDistrictStatusDistribution(Long districtId);

    /** 部门评分分布（1-5星各多少条） */
    List<Map<String, Object>> getDeptRatingDistribution(Long deptId);

    /** 区域评分分布（1-5星各多少条） */
    List<Map<String, Object>> getDistrictRatingDistribution(Long districtId);

    /** 部门近6个月工单趋势 */
    List<Map<String, Object>> getDeptMonthlyTrend(Long deptId);

    /** 区域近6个月工单趋势 */
    List<Map<String, Object>> getDistrictMonthlyTrend(Long districtId);

    /** 部门工单分页列表 */
    PageResult<BizWorkorder> getDeptWorkorderList(Long deptId, Integer page, Integer pageSize);

    /** 区域工单分页列表 */
    PageResult<BizWorkorder> getDistrictWorkorderList(Long districtId, Integer page, Integer pageSize);
}
