package com.gov.chengdu.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {
    private String userName;
    private String roleName;
    private String currentDate;
    private long totalOrders;
    private long pendingAssign;
    private long processing;
    private long pendingFeedback;
    private long completed;
    private long overdue;
    private double satisfactionRate;
    private long todayNew;
    private List<Map<String, Object>> monthlyTrend;
    private List<Map<String, Object>> districtDistribution;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> recentOrders;
    private List<Map<String, Object>> recentNotices;
    private List<Map<String, Object>> unreadNotifications;
}
