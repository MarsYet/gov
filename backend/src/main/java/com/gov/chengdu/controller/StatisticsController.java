package com.gov.chengdu.controller;

import com.gov.chengdu.common.Result;
import com.gov.chengdu.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    /**
     * 获取部门统计信息
     */
    @GetMapping("/dept")
    public Result<Map<String, Object>> getDeptStatistics(@RequestParam Long deptId) {
        Map<String, Object> stats = statisticsService.getDeptStatistics(deptId);
        return Result.ok(stats);
    }
    
    /**
     * 获取地区统计信息
     */
    @GetMapping("/district")
    public Result<Map<String, Object>> getDistrictStatistics(@RequestParam Long districtId) {
        Map<String, Object> stats = statisticsService.getDistrictStatistics(districtId);
        return Result.ok(stats);
    }
    
    /**
     * 获取部门评分统计
     */
    @GetMapping("/dept/rating")
    public Result<List<Map<String, Object>>> getDeptRatingStatistics(@RequestParam Long deptId) {
        List<Map<String, Object>> stats = statisticsService.getDeptRatingStatistics(deptId);
        return Result.ok(stats);
    }
    
    /**
     * 获取地区评分统计
     */
    @GetMapping("/district/rating")
    public Result<List<Map<String, Object>>> getDistrictRatingStatistics(@RequestParam Long districtId) {
        List<Map<String, Object>> stats = statisticsService.getDistrictRatingStatistics(districtId);
        return Result.ok(stats);
    }
    
    @GetMapping("/dept/monthly")
    public Result<List<Map<String, Object>>> getDeptMonthlyStatistics(@RequestParam Long deptId) {
        List<Map<String, Object>> stats = statisticsService.getDeptMonthlyStatistics(deptId);
        return Result.ok(stats);
    }
    
    @GetMapping("/district/monthly")
    public Result<List<Map<String, Object>>> getDistrictMonthlyStatistics(@RequestParam Long districtId) {
        List<Map<String, Object>> stats = statisticsService.getDistrictMonthlyStatistics(districtId);
        return Result.ok(stats);
    }
}
