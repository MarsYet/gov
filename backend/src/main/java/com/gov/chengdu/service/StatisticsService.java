package com.gov.chengdu.service;

import java.util.List;
import java.util.Map;

public interface StatisticsService {
    Map<String, Object> getDeptStatistics(Long deptId);
    Map<String, Object> getDistrictStatistics(Long districtId);
    List<Map<String, Object>> getDeptRatingStatistics(Long deptId);
    List<Map<String, Object>> getDistrictRatingStatistics(Long districtId);
    List<Map<String, Object>> getDeptMonthlyStatistics(Long deptId);
    List<Map<String, Object>> getDistrictMonthlyStatistics(Long districtId);
}
