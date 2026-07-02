package com.gov.chengdu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.dto.AssignDTO;
import com.gov.chengdu.dto.ProcessDTO;
import com.gov.chengdu.dto.RateDTO;
import com.gov.chengdu.dto.WorkorderDTO;
import com.gov.chengdu.entity.BizProcessStep;
import com.gov.chengdu.entity.BizWorkorder;
import com.gov.chengdu.vo.DashboardVO;
import com.gov.chengdu.vo.StatisticsVO;

import java.util.List;
import java.util.Map;

public interface BizWorkorderService extends IService<BizWorkorder> {
    BizWorkorder createOrder(Long userId, WorkorderDTO dto);
    void assignOrder(Long adminId, AssignDTO dto);
    void processOrder(Long staffId, ProcessDTO dto);
    String completeOrder(Long staffId, ProcessDTO dto);
    void rateOrder(Long citizenId, RateDTO dto);
    void returnOrder(Long adminId, Long orderId, String reason);
    Page<BizWorkorder> pageOrders(int page, int size, String keyword, String status, Long categoryId,
                                   Long districtId, Long deptId, String startDate, String endDate);
    BizWorkorder getOrderDetail(Long orderId);
    List<Map<String, Object>> getOrderLogs(Long orderId);
    DashboardVO getDashboard(Long userId);
    StatisticsVO getStatistics(Long districtId);
    Page<BizWorkorder> myOrders(Long userId, int page, int size, String status);

    // 政务服务事项办理新方法
    PageResult<BizWorkorder> getMyApplications(int page, int size, Long submitterId, String status);
    List<BizProcessStep> getProcessSteps(Long orderId);
    void acceptOrder(Long adminId, Long orderId);
    void rejectOrder(Long adminId, Long orderId, String reason);
    void approveOrder(Long adminId, Long orderId, String opinion);
}
