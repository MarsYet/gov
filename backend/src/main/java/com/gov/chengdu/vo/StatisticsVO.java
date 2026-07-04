package com.gov.chengdu.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class StatisticsVO {
    private long totalOrders;
    private long pendingAssign;
    private long processing;
    private long pendingFeedback;
    private long completed;
    private long returned;
    private long overdue;
    private double satisfactionRate;
    private double completionRate;
    private List<Map<String, Object>> districtStats;
    private List<Map<String, Object>> deptStats;
    private List<Map<String, Object>> categoryStats;
    private List<Map<String, Object>> monthlyTrend;
    private List<Map<String, Object>> ratingDistribution;

    // 前端别名 getter（@JsonIgnore 防止序列化到缓存 JSON 中产生重复字段）
    @JsonIgnore
    public long getTotal() { return totalOrders; }

    @JsonIgnore
    public long getOverdueCount() { return overdue; }
}
