package com.gov.chengdu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.annotation.OperationLog;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.annotation.RateLimit;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.*;
import com.gov.chengdu.mapper.SysCategoryMapper;
import com.gov.chengdu.mapper.SysDeptMapper;
import com.gov.chengdu.mapper.SysDistrictMapper;
import com.gov.chengdu.mapper.SysUserMapper;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.service.BizComplaintLogService;
import com.gov.chengdu.service.BizComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final BizComplaintService complaintService;
    private final BizComplaintLogService complaintLogService;
    private final SecurityUtil securityUtil;
    private final SysUserMapper userMapper;
    private final SysDeptMapper deptMapper;
    private final SysDistrictMapper districtMapper;
    private final SysCategoryMapper categoryMapper;

    // ============================================================
    // 市民端：提交投诉/建议/举报/反映
    // ============================================================

    @OperationLog(module = "投诉建议", action = "提交")
    @RateLimit(key = "submit", limit = 3, window = 60, message = "提交过于频繁，请1分钟后再试")
    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('citizen')")
    public Result<BizComplaint> submit(@RequestBody Map<String, Object> body) {
        try {
            Long userId = securityUtil.currentUserId();
            SysUser user = userMapper.selectById(userId);

            String type = (String) body.get("type");
            String title = (String) body.get("title");
            String content = (String) body.get("content");
            Long districtId = body.get("districtId") != null ? Long.valueOf(body.get("districtId").toString()) : null;
            Long categoryId = body.get("categoryId") != null ? Long.valueOf(body.get("categoryId").toString()) : null;
            String priority = (String) body.get("priority");
            String attachUrls = body.get("attachUrls") != null ? body.get("attachUrls").toString() : null;

            if (type == null || title == null || content == null) {
                return Result.fail("类型、标题、内容不能为空");
            }

            BizComplaint complaint = new BizComplaint();
            complaint.setComplaintNo(generateComplaintNo());
            complaint.setType(type);
            complaint.setTitle(title);
            complaint.setContent(content);
            complaint.setSubmitterId(userId);
            complaint.setSubmitterName(user.getRealName());
            complaint.setPriority(priority != null ? priority : "normal");
            complaint.setAttachUrls(attachUrls);
            complaint.setStatus("pending");

            // 根据区ID和分类自动匹配部门
            if (districtId != null) {
                complaint.setDistrictId(districtId);
                SysDistrict d = districtMapper.selectById(districtId);
                if (d != null) {
                    complaint.setDistrictName(d.getDistrictName());
                }
            }

            if (categoryId != null && districtId != null) {
                SysCategory category = categoryMapper.selectById(categoryId);
                if (category != null && category.getTargetDept() != null) {
                    SysDept dept = deptMapper.selectOne(
                        new LambdaQueryWrapper<SysDept>()
                            .eq(SysDept::getDistrictId, districtId)
                            .eq(SysDept::getDeptType, category.getTargetDept())
                    );
                    if (dept != null) {
                        complaint.setDeptId(dept.getId());
                        complaint.setDeptName(dept.getDeptName());
                    }
                }
            }

            complaintService.save(complaint);

            // 记录日志
            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(complaint.getId());
            log.setAction("submit");
            log.setOperatorId(userId);
            log.setOperatorName(user.getRealName());
            log.setContent("市民提交" + getTypeLabel(type));
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("提交成功", complaint);
        } catch (Exception e) {
            return Result.fail("提交失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 市民端：我的投诉列表
    // ============================================================

    @GetMapping("/my")
    public Result<PageResult<BizComplaint>> myComplaints(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<BizComplaint> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizComplaint::getSubmitterId, securityUtil.currentUserId());
        if (type != null && !type.isEmpty()) wrapper.eq(BizComplaint::getType, type);
        if (status != null && !status.isEmpty()) wrapper.eq(BizComplaint::getStatus, status);
        wrapper.orderByDesc(BizComplaint::getCreateTime);

        Page<BizComplaint> result = complaintService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }

    // ============================================================
    // 管理端：投诉列表（按权限过滤）
    // ============================================================

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('dept_admin','district_admin','city_admin','super_admin','staff')")
    public Result<PageResult<BizComplaint>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String keyword) {
        
        String roleCode = securityUtil.currentRoleCode();
        SysUser currentUser = userMapper.selectById(securityUtil.currentUserId());

        LambdaQueryWrapper<BizComplaint> wrapper = new LambdaQueryWrapper<>();
        
        // 按权限过滤
        if ("district_admin".equals(roleCode) && currentUser.getDistrictId() != null) {
            wrapper.eq(BizComplaint::getDistrictId, currentUser.getDistrictId());
        } else if ("dept_admin".equals(roleCode) && currentUser.getDeptId() != null) {
            wrapper.eq(BizComplaint::getDeptId, currentUser.getDeptId());
        } else if ("staff".equals(roleCode) && currentUser.getDeptId() != null) {
            wrapper.eq(BizComplaint::getDeptId, currentUser.getDeptId());
        }

        if (type != null && !type.isEmpty()) wrapper.eq(BizComplaint::getType, type);
        if (status != null && !status.isEmpty()) wrapper.eq(BizComplaint::getStatus, status);
        if (districtId != null) wrapper.eq(BizComplaint::getDistrictId, districtId);
        if (deptId != null) wrapper.eq(BizComplaint::getDeptId, deptId);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(BizComplaint::getTitle, keyword)
                    .or().like(BizComplaint::getContent, keyword)
                    .or().like(BizComplaint::getComplaintNo, keyword));
        }
        wrapper.orderByDesc(BizComplaint::getCreateTime);

        Page<BizComplaint> result = complaintService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, size));
    }

    // ============================================================
    // 详情
    // ============================================================

    @GetMapping("/detail/{id}")
    public Result<BizComplaint> detail(@PathVariable Long id) {
        BizComplaint complaint = complaintService.getById(id);
        if (complaint == null) return Result.fail("不存在");
        return Result.ok(complaint);
    }

    @GetMapping("/logs/{id}")
    public Result<List<BizComplaintLog>> logs(@PathVariable Long id) {
        List<BizComplaintLog> logs = complaintLogService.list(
            new LambdaQueryWrapper<BizComplaintLog>()
                .eq(BizComplaintLog::getComplaintId, id)
                .orderByAsc(BizComplaintLog::getCreateTime)
        );
        return Result.ok(logs);
    }

    // ============================================================
    // 管理端：受理
    // ============================================================

    @OperationLog(module = "投诉建议", action = "受理")
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasAnyRole('dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> accept(@PathVariable Long id) {
        try {
            BizComplaint complaint = complaintService.getById(id);
            if (complaint == null) return Result.fail("不存在");
            if (!"pending".equals(complaint.getStatus())) return Result.fail("当前状态不可受理");

            SysUser operator = userMapper.selectById(securityUtil.currentUserId());
            complaint.setStatus("processing");
            complaint.setHandlerId(operator.getId());
            complaint.setHandlerName(operator.getRealName());
            complaintService.updateById(complaint);

            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(id);
            log.setAction("accept");
            log.setOperatorId(operator.getId());
            log.setOperatorName(operator.getRealName());
            log.setContent("已受理");
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("受理成功");
        } catch (Exception e) {
            return Result.fail("受理失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 管理端：转办（分配给其他部门）
    // ============================================================

    @OperationLog(module = "投诉建议", action = "转办")
    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('district_admin','city_admin','super_admin')")
    public Result<String> assign(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            BizComplaint complaint = complaintService.getById(id);
            if (complaint == null) return Result.fail("不存在");

            Long newDeptId = Long.valueOf(body.get("deptId").toString());
            SysDept newDept = deptMapper.selectById(newDeptId);
            if (newDept == null) return Result.fail("部门不存在");

            SysUser operator = userMapper.selectById(securityUtil.currentUserId());
            String oldDeptName = complaint.getDeptName();
            complaint.setDeptId(newDeptId);
            complaint.setDeptName(newDept.getDeptName());
            complaintService.updateById(complaint);

            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(id);
            log.setAction("assign");
            log.setOperatorId(operator.getId());
            log.setOperatorName(operator.getRealName());
            log.setContent("从【" + oldDeptName + "】转办至【" + newDept.getDeptName() + "】");
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("转办成功");
        } catch (Exception e) {
            return Result.fail("转办失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 管理端：处理并办结
    // ============================================================

    @OperationLog(module = "投诉建议", action = "办结")
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('staff','dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> complete(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            BizComplaint complaint = complaintService.getById(id);
            if (complaint == null) return Result.fail("不存在");

            SysUser operator = userMapper.selectById(securityUtil.currentUserId());
            String result = (String) body.get("result");

            complaint.setStatus("completed");
            complaint.setHandleResult(result);
            complaint.setHandlerId(operator.getId());
            complaint.setHandlerName(operator.getRealName());
            complaint.setHandleTime(LocalDateTime.now());
            complaintService.updateById(complaint);

            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(id);
            log.setAction("complete");
            log.setOperatorId(operator.getId());
            log.setOperatorName(operator.getRealName());
            log.setContent("办结：" + (result != null ? result : ""));
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("办结成功");
        } catch (Exception e) {
            return Result.fail("办结失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 管理端：退回
    // ============================================================

    @OperationLog(module = "投诉建议", action = "退回")
    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('dept_admin','district_admin','city_admin','super_admin')")
    public Result<String> reject(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            BizComplaint complaint = complaintService.getById(id);
            if (complaint == null) return Result.fail("不存在");

            SysUser operator = userMapper.selectById(securityUtil.currentUserId());
            String reason = (String) body.get("reason");

            complaint.setStatus("rejected");
            complaint.setHandleResult(reason);
            complaint.setHandlerId(operator.getId());
            complaint.setHandlerName(operator.getRealName());
            complaint.setHandleTime(LocalDateTime.now());
            complaintService.updateById(complaint);

            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(id);
            log.setAction("reject");
            log.setOperatorId(operator.getId());
            log.setOperatorName(operator.getRealName());
            log.setContent("退回：" + (reason != null ? reason : ""));
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("已退回");
        } catch (Exception e) {
            return Result.fail("退回失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 市民端：评价
    // ============================================================

    @OperationLog(module = "投诉建议", action = "评价")
    @PostMapping("/{id}/rate")
    @PreAuthorize("hasAnyRole('citizen')")
    public Result<String> rate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            BizComplaint complaint = complaintService.getById(id);
            if (complaint == null) return Result.fail("不存在");
            if (!securityUtil.currentUserId().equals(complaint.getSubmitterId())) {
                return Result.fail("只有提交人可以评价");
            }
            if (!"completed".equals(complaint.getStatus())) {
                return Result.fail("只有已办结的才能评价");
            }

            Integer rating = Integer.valueOf(body.get("rating").toString());
            String comment = (String) body.get("comment");

            complaint.setRating(rating);
            complaint.setRatingComment(comment);
            complaintService.updateById(complaint);

            SysUser operator = userMapper.selectById(securityUtil.currentUserId());
            BizComplaintLog log = new BizComplaintLog();
            log.setComplaintId(id);
            log.setAction("rate");
            log.setOperatorId(operator.getId());
            log.setOperatorName(operator.getRealName());
            log.setContent("评价评分：" + rating + "星，评价内容：" + (comment != null ? comment : ""));
            log.setCreateTime(LocalDateTime.now());
            complaintLogService.save(log);

            return Result.ok("评价成功");
        } catch (Exception e) {
            return Result.fail("评价失败：" + e.getMessage());
        }
    }

    // ============================================================
    // 工具方法
    // ============================================================

    private String generateComplaintNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = complaintService.count(
            new LambdaQueryWrapper<BizComplaint>()
                .likeRight(BizComplaint::getComplaintNo, "TS" + dateStr)
        );
        return "TS" + dateStr + String.format("%05d", count + 1);
    }

    private String getTypeLabel(String type) {
        switch (type) {
            case "complaint": return "投诉";
            case "suggestion": return "建议";
            case "report": return "举报";
            case "reflection": return "反映";
            default: return type;
        }
    }
}
