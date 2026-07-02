package com.gov.chengdu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.chengdu.entity.BizWorkorder;
import com.gov.chengdu.mapper.BizWorkorderMapper;
import com.gov.chengdu.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {
    
    private final BizWorkorderMapper workorderMapper;
    
    @Override
    public Map<String, Object> getDeptStatistics(Long deptId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询该部门所有工单
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDeptId, deptId);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        // 统计各状态数量
        long total = workorders.size();
        long pending = workorders.stream().filter(w -> "待受理".equals(w.getStatus())).count();
        long processing = workorders.stream().filter(w -> "受理中".equals(w.getStatus()) || "审批中".equals(w.getStatus()) || "待办结".equals(w.getStatus())).count();
        long completed = workorders.stream().filter(w -> "已办结".equals(w.getStatus()) || "已完成".equals(w.getStatus())).count();
        long rejected = workorders.stream().filter(w -> "已驳回".equals(w.getStatus())).count();
        
        // 统计评分
        List<Integer> ratings = workorders.stream()
            .map(BizWorkorder::getRating)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        double avgRating = ratings.isEmpty() ? 0 : ratings.stream().mapToInt(Integer::intValue).average().orElse(0);
        
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("processing", processing);
        stats.put("completed", completed);
        stats.put("rejected", rejected);
        stats.put("avgRating", avgRating);
        stats.put("ratingCount", ratings.size());
        
        return stats;
    }
    
    @Override
    public Map<String, Object> getDistrictStatistics(Long districtId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询该地区所有工单
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDistrictId, districtId);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        // 统计各状态数量
        long total = workorders.size();
        long pending = workorders.stream().filter(w -> "待受理".equals(w.getStatus())).count();
        long processing = workorders.stream().filter(w -> "受理中".equals(w.getStatus()) || "审批中".equals(w.getStatus()) || "待办结".equals(w.getStatus())).count();
        long completed = workorders.stream().filter(w -> "已办结".equals(w.getStatus()) || "已完成".equals(w.getStatus())).count();
        long rejected = workorders.stream().filter(w -> "已驳回".equals(w.getStatus())).count();
        
        // 统计评分
        List<Integer> ratings = workorders.stream()
            .map(BizWorkorder::getRating)
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        double avgRating = ratings.isEmpty() ? 0 : ratings.stream().mapToInt(Integer::intValue).average().orElse(0);
        
        stats.put("total", total);
        stats.put("pending", pending);
        stats.put("processing", processing);
        stats.put("completed", completed);
        stats.put("rejected", rejected);
        stats.put("avgRating", avgRating);
        stats.put("ratingCount", ratings.size());
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getDeptRatingStatistics(Long deptId) {
        // 查询该部门有评分的工单
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDeptId, deptId)
               .isNotNull(BizWorkorder::getRating);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        // 按评分分组统计
        Map<Integer, Long> ratingCounts = workorders.stream()
            .collect(Collectors.groupingBy(BizWorkorder::getRating, Collectors.counting()));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("rating", i);
            item.put("count", ratingCounts.getOrDefault(i, 0L));
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getDistrictRatingStatistics(Long districtId) {
        // 查询该地区有评分的工单
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDistrictId, districtId)
               .isNotNull(BizWorkorder::getRating);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        // 按评分分组统计
        Map<Integer, Long> ratingCounts = workorders.stream()
            .collect(Collectors.groupingBy(BizWorkorder::getRating, Collectors.counting()));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("rating", i);
            item.put("count", ratingCounts.getOrDefault(i, 0L));
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getDeptMonthlyStatistics(Long deptId) {
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDeptId, deptId);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            String month = java.time.LocalDate.now().minusMonths(i).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            long count = workorders.stream().filter(o -> o.getCreateTime() != null && 
                o.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")).equals(month)).count();
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("count", count);
            result.add(item);
        }
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getDistrictMonthlyStatistics(Long districtId) {
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getDistrictId, districtId);
        List<BizWorkorder> workorders = workorderMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            String month = java.time.LocalDate.now().minusMonths(i).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            long count = workorders.stream().filter(o -> o.getCreateTime() != null && 
                o.getCreateTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM")).equals(month)).count();
            Map<String, Object> item = new HashMap<>();
            item.put("month", month);
            item.put("count", count);
            result.add(item);
        }
        return result;
    }
}
