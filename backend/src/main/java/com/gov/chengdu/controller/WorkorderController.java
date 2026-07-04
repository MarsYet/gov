package com.gov.chengdu.controller;

import com.gov.chengdu.annotation.OperationLog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.annotation.RateLimit;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.dto.AssignDTO;
import com.gov.chengdu.dto.ProcessDTO;
import com.gov.chengdu.dto.RateDTO;
import com.gov.chengdu.dto.WorkorderDTO;
import com.gov.chengdu.entity.BizProcessStep;
import com.gov.chengdu.entity.BizWorkorder;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.BizWorkorderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workorder")
@RequiredArgsConstructor
public class WorkorderController {

    private final BizWorkorderService workorderService;
    private final SecurityUtil securityUtil;

    @OperationLog(module = "工单管理", action = "创建")
    @RateLimit(key = "submit", limit = 3, window = 60, message = "提交过于频繁，请1分钟后再试")
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('citizen')")
    public Result<BizWorkorder> create(@Valid @RequestBody WorkorderDTO dto) {
        try {
            BizWorkorder order = workorderService.createOrder(securityUtil.currentUserId(), dto);
            return Result.ok("申请提交成功", order);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "分配")
    @PutMapping("/assign")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> assign(@Valid @RequestBody AssignDTO dto) {
        try {
            workorderService.assignOrder(securityUtil.currentUserId(), dto);
            return Result.ok("分配成功");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "处理")
    @PostMapping("/process")
    @PreAuthorize("hasAnyRole('staff')")
    public Result<String> process(@RequestBody ProcessDTO dto) {
        try {
            workorderService.processOrder(securityUtil.currentUserId(), dto);
            return Result.ok("办理记录已保存");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "办结")
    @PutMapping("/complete")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> complete(@RequestBody ProcessDTO dto) {
        try {
            String msg = workorderService.completeOrder(securityUtil.currentUserId(), dto);
            return Result.ok(msg);
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "评价")
    @PutMapping("/rate")
    @PreAuthorize("hasAnyRole('citizen')")
    public Result<String> rate(@Valid @RequestBody RateDTO dto) {
        try {
            workorderService.rateOrder(securityUtil.currentUserId(), dto);
            return Result.ok("评价成功");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @PutMapping("/remark")
    @PreAuthorize("hasAnyRole('citizen')")
    public Result<String> addRemark(@RequestBody Map<String, Object> body) {
        try {
            Long orderId = Long.valueOf(body.get("orderId").toString());
            String remark = (String) body.get("remark");
            BizWorkorder order = workorderService.getById(orderId);
            if (order == null) return Result.fail("申请不存在");
            if (!securityUtil.currentUserId().equals(order.getSubmitterId())) return Result.fail("只有申请人可以添加备注");
            order.setUserRemark(remark);
            workorderService.updateById(order);
            return Result.ok("备注已保存");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "退回")
    @PutMapping("/return/{id}")
    @PreAuthorize("hasAnyRole('dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> returnOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        try {
            String reason = params != null ? params.get("reason") : null;
            workorderService.returnOrder(securityUtil.currentUserId(), id, reason);
            return Result.ok("申请已退回");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    // ============================================================
    // 政务服务事项办理 - 新端点
    // ============================================================

    @GetMapping("/my-applications")
    public Result<PageResult<BizWorkorder>> myApplications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        PageResult<BizWorkorder> result = workorderService.getMyApplications(page, size, securityUtil.currentUserId(), status);
        return Result.ok(result);
    }

    @GetMapping("/{id}/steps")
    public Result<List<BizProcessStep>> steps(@PathVariable Long id) {
        return Result.ok(workorderService.getProcessSteps(id));
    }

    @OperationLog(module = "工单管理", action = "受理")
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> accept(@PathVariable Long id) {
        try {
            workorderService.acceptOrder(securityUtil.currentUserId(), id);
            return Result.ok("受理成功");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "驳回")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> reject(@PathVariable Long id, @RequestParam(required = false) String reason) {
        try {
            workorderService.rejectOrder(securityUtil.currentUserId(), id, reason);
            return Result.ok("已驳回");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    @OperationLog(module = "工单管理", action = "审批")
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> approve(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            String opinion = body != null ? body.get("opinion") : null;
            workorderService.approveOrder(securityUtil.currentUserId(), id, opinion);
            return Result.ok("审批通过");
        } catch (RuntimeException e) {
            return Result.fail(e.getMessage());
        }
    }

    // ============================================================
    // 通用端点
    // ============================================================

    @GetMapping("/list")
    public Result<PageResult<BizWorkorder>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Page<BizWorkorder> result = workorderService.pageOrders(page, size, keyword, status,
                categoryId, districtId, deptId, startDate, endDate);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }

    @GetMapping("/detail/{id}")
    public Result<BizWorkorder> detail(@PathVariable Long id) {
        return Result.ok(workorderService.getOrderDetail(id));
    }

    @GetMapping("/logs/{id}")
    public Result<List<Map<String, Object>>> logs(@PathVariable Long id) {
        return Result.ok(workorderService.getOrderLogs(id));
    }

    @GetMapping("/my")
    public Result<PageResult<BizWorkorder>> myOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        Page<BizWorkorder> result = workorderService.myOrders(securityUtil.currentUserId(), page, size, status);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }
}
