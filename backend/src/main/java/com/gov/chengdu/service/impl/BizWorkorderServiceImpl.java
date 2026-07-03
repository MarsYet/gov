package com.gov.chengdu.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.dto.AssignDTO;
import com.gov.chengdu.dto.ProcessDTO;
import com.gov.chengdu.dto.RateDTO;
import com.gov.chengdu.dto.WorkorderDTO;
import com.gov.chengdu.entity.*;
import com.gov.chengdu.mq.MqProducer;
import com.gov.chengdu.mapper.*;
import com.gov.chengdu.service.BizWorkorderService;
import com.gov.chengdu.vo.DashboardVO;
import com.gov.chengdu.vo.StatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BizWorkorderServiceImpl extends ServiceImpl<BizWorkorderMapper, BizWorkorder> implements BizWorkorderService {

    private final BizWorkorderLogMapper workorderLogMapper;
    private final BizProcessStepMapper processStepMapper;
    private final SysCategoryMapper categoryMapper;
    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;
    private final SysDistrictMapper districtMapper;
    private final SysNoticeMapper noticeMapper;
    private final SysNotificationMapper notificationMapper;
    private final MqProducer mqProducer;
    private final BizWorkorderMapper workorderMapper;
    private final com.gov.chengdu.service.BizCertificateService certificateService;
    private final com.gov.chengdu.mapper.BizServiceItemMapper serviceItemMapper;

    // ============================================================
    // 政务服务事项办理流程
    // 状态流转：待受理 → 受理中 → 审批中 → 待办结 → 已办结
    // 驳回：待受理 → 已驳回
    // processStep: 0=提交申请, 1=窗口受理, 2=部门审批, 3=办结发证
    // ============================================================

    @Override
    @Transactional
    public BizWorkorder createOrder(Long userId, WorkorderDTO dto) {
        SysUser submitter = userMapper.selectById(userId);
        SysDistrict district = districtMapper.selectById(dto.getDistrictId());
        SysCategory category = categoryMapper.selectById(dto.getCategoryId());

        // 查找事项信息获取差异化配置
        BizServiceItem serviceItem = null;
        if (dto.getItemId() != null) {
            serviceItem = serviceItemMapper.selectById(dto.getItemId());
        }

        // 根据分类找到目标部门
        SysDept targetDept = null;
        if (serviceItem != null && serviceItem.getDeptName() != null && !serviceItem.getDeptName().isEmpty()) {
            targetDept = deptMapper.selectOne(
                    new LambdaQueryWrapper<SysDept>()
                            .eq(SysDept::getDistrictId, dto.getDistrictId())
                            .eq(SysDept::getDeptName, serviceItem.getDeptName())
            );
        }
        if (targetDept == null) {
            targetDept = deptMapper.selectOne(
                    new LambdaQueryWrapper<SysDept>()
                            .eq(SysDept::getDistrictId, dto.getDistrictId())
                            .eq(SysDept::getDeptType, category.getTargetDept())
            );
        }
        if (targetDept == null) {
            throw new RuntimeException("未找到对应办理部门，请联系管理员");
        }

        BizWorkorder order = new BizWorkorder();
        order.setOrderNo(generateOrderNo());
        order.setApplyNo("AP" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") +
                String.format("%04d", (int) (Math.random() * 10000)));
        order.setTitle(dto.getTitle());
        order.setCategoryId(category.getId());
        order.setCategoryName(category.getCategoryName());
        // 设置服务对象和企业信息
        String targetAudience = "个人";
        if (dto.getTargetAudience() != null) {
            targetAudience = dto.getTargetAudience();
        }
        if (serviceItem != null && serviceItem.getTargetAudience() != null && !serviceItem.getTargetAudience().isEmpty()) {
            targetAudience = serviceItem.getTargetAudience();
        }
        order.setTargetAudience(targetAudience);
        order.setCompanyName(dto.getCompanyName());
        order.setLegalPerson(dto.getLegalPerson());
        order.setBusinessLicense(dto.getBusinessLicense());
        order.setItemId(dto.getItemId());
        order.setApplicantIdCard(dto.getIdCard());
        order.setMaterialsJson(dto.getMaterialsJson());
        order.setContent(dto.getContent());
        order.setSubmitterId(userId);
        order.setSubmitterName(submitter.getRealName());
        order.setContactName(dto.getContactName());
        order.setContactPhone(dto.getContactPhone());
        order.setDistrictId(district.getId());
        order.setDistrictName(district.getDistrictName());
        order.setAddress(dto.getAddress());
        order.setUrgency(dto.getUrgency() != null ? dto.getUrgency() : "普通");
        order.setAttachUrls(dto.getAttachUrls() != null ? JSONUtil.toJsonStr(dto.getAttachUrls()) : null);
        order.setDeptId(targetDept.getId());
        order.setDeptName(targetDept.getDeptName());
        order.setStatus("待受理");
        order.setProcessStep(0);
        order.setDeadline(LocalDateTime.now().plusDays(7));
        save(order);

        // 记录流程节点：step 0 提交申请
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(0);
        step.setStepName("提交申请");
        step.setAction("submit");
        step.setOpinion(dto.getContent());
        step.setOperatorId(userId);
        step.setOperatorName(submitter.getRealName());
        step.setDeptId(targetDept.getId());
        step.setDeptName(targetDept.getDeptName());
        step.setStatus("待受理");
        processStepMapper.insert(step);

        // 记录操作日志
        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("submit");
        log.setActionDesc("市民提交申请");
        log.setContent(dto.getContent());
        log.setOperatorId(userId);
        log.setOperatorName(submitter.getRealName());
        log.setOperatorRole("citizen");
        log.setToStatus("待受理");
        workorderLogMapper.insert(log);

        // 发送通知给部门管理员
        List<SysUser> deptAdmins = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeptId, targetDept.getId())
                        .eq(SysUser::getRoleCode, "dept_admin")
        );
        for (SysUser admin : deptAdmins) {
            SysNotification notif = new SysNotification();
            notif.setUserId(admin.getId());
            notif.setTitle("新政务服务申请待受理");
            notif.setContent("收到新申请【" + order.getOrderNo() + "】" + order.getTitle() + "，请及时受理");
            notif.setType("workorder");
            notif.setRelatedId(order.getId());
            notificationMapper.insert(notif);
        }

        return order;
    }

    @Override
    @Transactional
    public void acceptOrder(Long adminId, Long orderId) {
        BizWorkorder order = getById(orderId);
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"待受理".equals(order.getStatus())) throw new RuntimeException("当前状态不可受理");

        SysUser admin = userMapper.selectById(adminId);
        if (admin == null) throw new RuntimeException("操作人不存在");

        String oldStatus = order.getStatus();
        order.setStatus("受理中");
        order.setProcessStep(1);
        order.setAcceptTime(LocalDateTime.now());
        order.setAssigneeId(adminId);
        order.setAssigneeName(admin.getRealName());
        updateById(order);

        // 记录流程节点：step 1 窗口受理
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(1);
        step.setStepName("窗口受理");
        step.setAction("accept");
        step.setOpinion("窗口受理通过");
        step.setOperatorId(adminId);
        step.setOperatorName(admin.getRealName());
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("受理中");
        processStepMapper.insert(step);

        // 记录操作日志
        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("accept");
        log.setActionDesc("窗口受理");
        log.setContent("窗口受理通过，进入审批环节");
        log.setOperatorId(adminId);
        log.setOperatorName(admin.getRealName());
        log.setOperatorRole(admin.getRoleCode());
        log.setFromStatus(oldStatus);
        log.setToStatus("受理中");
        workorderLogMapper.insert(log);

        // 通知提交人
        if (order.getSubmitterId() != null) {
            SysNotification notif = new SysNotification();
            notif.setUserId(order.getSubmitterId());
            notif.setTitle("申请已受理");
            notif.setContent("您的申请【" + order.getOrderNo() + "】" + order.getTitle() + "已被受理，请耐心等待审批");
            notif.setType("workorder");
            notif.setRelatedId(order.getId());
            notificationMapper.insert(notif);
        }
    }

    @Override
    @Transactional
    public void rejectOrder(Long adminId, Long orderId, String reason) {
        BizWorkorder order = getById(orderId);
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"待受理".equals(order.getStatus())) throw new RuntimeException("当前状态不可驳回");

        SysUser admin = userMapper.selectById(adminId);
        if (admin == null) throw new RuntimeException("操作人不存在");

        String oldStatus = order.getStatus();
        order.setStatus("已驳回");
        order.setRejectReason(reason);
        order.setAcceptTime(LocalDateTime.now());
        updateById(order);

        // 记录流程节点：驳回
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(1);
        step.setStepName("窗口受理");
        step.setAction("reject");
        step.setOpinion(reason != null ? reason : "申请已被驳回");
        step.setOperatorId(adminId);
        step.setOperatorName(admin.getRealName());
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("已驳回");
        processStepMapper.insert(step);

        // 记录操作日志
        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("reject");
        log.setActionDesc("驳回申请");
        log.setContent(reason != null ? reason : "申请已被驳回");
        log.setOperatorId(adminId);
        log.setOperatorName(admin.getRealName());
        log.setOperatorRole(admin.getRoleCode());
        log.setFromStatus(oldStatus);
        log.setToStatus("已驳回");
        workorderLogMapper.insert(log);

        // 通知提交人
        if (order.getSubmitterId() != null) {
            SysNotification notif = new SysNotification();
            notif.setUserId(order.getSubmitterId());
            notif.setTitle("申请被驳回");
            notif.setContent("您的申请【" + order.getOrderNo() + "】" + order.getTitle() + "已被驳回"
                    + (reason != null ? "，原因：" + reason : ""));
            notif.setType("workorder");
            notif.setRelatedId(order.getId());
            notificationMapper.insert(notif);
        }
    }

    @Override
    @Transactional
    public void approveOrder(Long adminId, Long orderId, String opinion) {
        BizWorkorder order = getById(orderId);
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"受理中".equals(order.getStatus())) throw new RuntimeException("当前状态不可审批");

        SysUser admin = userMapper.selectById(adminId);
        if (admin == null) throw new RuntimeException("操作人不存在");

        String oldStatus = order.getStatus();
        order.setStatus("待办结");
        order.setProcessStep(2);
        updateById(order);

        // 记录流程节点：step 2 部门审批
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(2);
        step.setStepName("部门审批");
        step.setAction("approve");
        step.setOpinion(opinion != null ? opinion : "审批通过");
        step.setOperatorId(adminId);
        step.setOperatorName(admin.getRealName());
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("待办结");
        processStepMapper.insert(step);

        // 记录操作日志
        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("approve");
        log.setActionDesc("部门审批通过");
        log.setContent(opinion != null ? opinion : "审批通过");
        log.setOperatorId(adminId);
        log.setOperatorName(admin.getRealName());
        log.setOperatorRole(admin.getRoleCode());
        log.setFromStatus(oldStatus);
        log.setToStatus("待办结");
        workorderLogMapper.insert(log);

        // 通知提交人
        if (order.getSubmitterId() != null) {
            SysNotification notif = new SysNotification();
            notif.setUserId(order.getSubmitterId());
            notif.setTitle("申请审批通过");
            notif.setContent("您的申请【" + order.getOrderNo() + "】" + order.getTitle() + "审批已通过，等待办结发证");
            notif.setType("workorder");
            notif.setRelatedId(order.getId());
            notificationMapper.insert(notif);
        }
    }

    @Override
    public PageResult<BizWorkorder> getMyApplications(int page, int size, Long submitterId, String status) {
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizWorkorder::getSubmitterId, submitterId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(BizWorkorder::getStatus, status);
        }
        wrapper.orderByDesc(BizWorkorder::getCreateTime);
        Page<BizWorkorder> result = page(new Page<>(page, size), wrapper);
        return PageResult.of(result.getTotal(), result.getRecords()).page(page, size);
    }

    @Override
    public List<BizProcessStep> getProcessSteps(Long orderId) {
        return processStepMapper.selectList(
                new LambdaQueryWrapper<BizProcessStep>()
                        .eq(BizProcessStep::getOrderId, orderId)
                        .orderByAsc(BizProcessStep::getStepOrder)
        );
    }

    // ============================================================
    // 旧方法适配新状态流程
    // ============================================================

    @Override
    @Transactional
    public void assignOrder(Long adminId, AssignDTO dto) {
        BizWorkorder order = getById(dto.getOrderId());
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"待受理".equals(order.getStatus()) && !"受理中".equals(order.getStatus()))
            throw new RuntimeException("当前状态不可分配");

        SysUser assignee = userMapper.selectById(dto.getAssigneeId());
        if (assignee == null) throw new RuntimeException("办理人员不存在");

        SysUser admin = userMapper.selectById(adminId);
        if (admin == null) throw new RuntimeException("操作人不存在");

        String oldStatus = order.getStatus();
        order.setAssigneeId(assignee.getId());
        order.setAssigneeName(assignee.getRealName());
        if ("待受理".equals(oldStatus)) {
            order.setStatus("受理中");
            order.setProcessStep(1);
            order.setAcceptTime(LocalDateTime.now());
        }
        updateById(order);

        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("assign");
        log.setActionDesc("分配给办理人员");
        log.setContent("分配给" + assignee.getRealName() + "办理");
        log.setOperatorId(adminId);
        log.setOperatorName(admin.getRealName());
        log.setOperatorRole(admin.getRoleCode());
        log.setFromStatus(oldStatus);
        log.setToStatus(order.getStatus());
        workorderLogMapper.insert(log);

        // 通知工作人员
        SysNotification notif = new SysNotification();
        notif.setUserId(assignee.getId());
        notif.setTitle("新的待办申请");
        notif.setContent("您有新申请【" + order.getOrderNo() + "】需要办理：" + order.getTitle());
        notif.setType("workorder");
        notif.setRelatedId(order.getId());
        notificationMapper.insert(notif);

        // 通知市民
        if (order.getSubmitterId() != null) {
            SysNotification citizenNotif = new SysNotification();
            citizenNotif.setUserId(order.getSubmitterId());
            citizenNotif.setTitle("申请已受理");
            citizenNotif.setContent("您的申请【" + order.getOrderNo() + "】已分配给" + assignee.getRealName() + "办理");
            citizenNotif.setType("workorder");
            citizenNotif.setRelatedId(order.getId());
            notificationMapper.insert(citizenNotif);
        }
    }

    @Override
    @Transactional
    public void processOrder(Long staffId, ProcessDTO dto) {
        BizWorkorder order = getById(dto.getOrderId());
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"受理中".equals(order.getStatus())) throw new RuntimeException("当前状态不可办理");

        SysUser staff = userMapper.selectById(staffId);
        if (staff == null) throw new RuntimeException("操作人不存在");
        if (!staffId.equals(order.getAssigneeId())) {
            throw new RuntimeException("您不是该申请的办理人员");
        }

        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("process");
        log.setActionDesc("填写办理记录");
        log.setContent(dto.getContent());
        log.setAttachUrls(dto.getAttachUrls() != null ? JSONUtil.toJsonStr(dto.getAttachUrls()) : null);
        log.setOperatorId(staffId);
        log.setOperatorName(staff.getRealName());
        log.setOperatorRole(staff.getRoleCode());
        log.setFromStatus("受理中");
        log.setToStatus("受理中");
        workorderLogMapper.insert(log);
    }

    @Override
    @Transactional
    public void returnOrder(Long adminId, Long orderId, String reason) {
        BizWorkorder order = getById(orderId);
        if (order == null) throw new RuntimeException("申请不存在");
        String status = order.getStatus();
        if (!"待受理".equals(status) && !"受理中".equals(status) && !"审批中".equals(status)) {
            throw new RuntimeException("只有待受理、受理中或审批中的申请可以退回");
        }

        SysUser admin = userMapper.selectById(adminId);
        if (admin == null) throw new RuntimeException("操作人不存在");
        String oldStatus = order.getStatus();
        order.setStatus("已退回");
        order.setResult(reason != null ? reason : "管理员退回");
        order.setRejectReason(reason);
        order.setAssigneeId(null);
        order.setAssigneeName(null);
        updateById(order);

        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("return");
        log.setActionDesc("管理员退回申请");
        log.setContent(reason != null ? reason : "退回申请，请重新处理");
        log.setOperatorId(adminId);
        log.setOperatorName(admin != null ? admin.getRealName() : "系统");
        log.setOperatorRole(admin != null ? admin.getRoleCode() : "admin");
        log.setFromStatus(oldStatus);
        log.setToStatus("已退回");
        workorderLogMapper.insert(log);

        // 记录流程节点：退回
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(1);
        step.setStepName("退回");
        step.setAction("return");
        step.setOpinion(reason);
        step.setOperatorId(adminId);
        step.setOperatorName(admin != null ? admin.getRealName() : "系统");
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("rejected");
        processStepMapper.insert(step);

        // 通知提交人
        if (order.getSubmitterId() != null) {
            SysNotification notification = new SysNotification();
            notification.setUserId(order.getSubmitterId());
            notification.setTitle("申请退回通知");
            notification.setContent("您的申请 [" + order.getOrderNo() + "] " + order.getTitle() + " 已被退回，原因：" + (reason != null ? reason : "无"));
            notification.setType("workorder");
            notification.setRelatedId(order.getId());
            notificationMapper.insert(notification);
        }
    }

    @Override
    @Transactional
    public String completeOrder(Long staffId, ProcessDTO dto) {
        BizWorkorder order = getById(dto.getOrderId());
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"待办结".equals(order.getStatus())) throw new RuntimeException("当前状态不可办结发证");

        SysUser staff = userMapper.selectById(staffId);
        if (staff == null) throw new RuntimeException("操作人不存在");

        String oldStatus = order.getStatus();
        order.setStatus("已办结");
        order.setProcessStep(3);
        order.setResult(dto.getResult());
        order.setResultAttach(dto.getResultAttach() != null ? JSONUtil.toJsonStr(dto.getResultAttach()) : null);
        order.setCompleteTime(LocalDateTime.now());
        order.setIsOverdue(order.getDeadline() != null && LocalDateTime.now().isAfter(order.getDeadline()) ? 1 : 0);
        updateById(order);

        // 记录流程节点：step 3 办结发证
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(3);
        step.setStepName("办结发证");
        step.setAction("complete");
        step.setOpinion(dto.getResult());
        step.setOperatorId(staffId);
        step.setOperatorName(staff.getRealName());
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("已办结");
        processStepMapper.insert(step);

        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("complete");
        log.setActionDesc("办结发证");
        log.setContent(dto.getResult());
        log.setAttachUrls(dto.getResultAttach() != null ? JSONUtil.toJsonStr(dto.getResultAttach()) : null);
        log.setOperatorId(staffId);
        log.setOperatorName(staff.getRealName());
        log.setOperatorRole(staff.getRoleCode());
        log.setFromStatus(oldStatus);
        log.setToStatus("已办结");
        workorderLogMapper.insert(log);

        // 通知市民
        if (order.getSubmitterId() != null) {
            SysNotification notif = new SysNotification();
            notif.setUserId(order.getSubmitterId());
            notif.setTitle("申请已办结");
            notif.setContent("您的申请【" + order.getOrderNo() + "】已办结，请查看结果并评价");
            notif.setType("workorder");
            notif.setRelatedId(order.getId());
            notificationMapper.insert(notif);
        }

        // 根据服务类型判断是否生成证件
        String returnMsg = "已办结";
        if (order.getItemId() != null) {
            BizServiceItem serviceItem = serviceItemMapper.selectById(order.getItemId());
            if (serviceItem != null && "证件".equals(serviceItem.getServiceType())) {
                // 自动生成证件
                BizCertificate cert = new BizCertificate();
                cert.setCertName(order.getTitle());
                cert.setCertNo("CERT" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") + String.format("%04d", (int)(Math.random() * 10000)));
                cert.setUserId(order.getSubmitterId());
                cert.setUserName(order.getSubmitterName());
                cert.setOrderId(order.getId());
                cert.setOrderNo(order.getOrderNo());
                cert.setItemName(order.getTitle());
                cert.setDeptName(order.getDeptName());
                cert.setStatus("completed");
                cert.setCompleteTime(LocalDateTime.now());
                cert.setElectronicCertUrl("https://gov-platform.oss-cn-wuhan.aliyuncs.com/certs/" + cert.getCertNo() + ".pdf");
                // 模拟邮寄信息
                cert.setDeliveryInfo("{\"company\":\"EMS\",\"trackingNo\":\"EMS" + cert.getCertNo().substring(3) + "\",\"status\":\"shipped\",\"trackingRecords\":[{\"time\":\"" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\",\"content\":\"证件已寄出\"}]}");
                certificateService.save(cert);
                returnMsg = "已办结发证";
            }
        }
        return returnMsg;
    }

    @Override
    @Transactional
    public void rateOrder(Long citizenId, RateDTO dto) {
        BizWorkorder order = getById(dto.getOrderId());
        if (order == null) throw new RuntimeException("申请不存在");
        if (!"已办结".equals(order.getStatus())) throw new RuntimeException("当前状态不可评价");
        if (!citizenId.equals(order.getSubmitterId())) throw new RuntimeException("只有提交人可以评价");

        String oldStatus = order.getStatus();
        order.setRating(dto.getRating());
        order.setRatingComment(dto.getRatingComment());
        order.setRatingTime(LocalDateTime.now());
        order.setStatus("已完成");
        updateById(order);

        SysUser citizen = userMapper.selectById(citizenId);

        BizWorkorderLog log = new BizWorkorderLog();
        log.setOrderId(order.getId());
        log.setOrderNo(order.getOrderNo());
        log.setAction("rate");
        log.setActionDesc("满意度评价");
        log.setContent("评分：" + dto.getRating() + "星" + (dto.getRatingComment() != null ? "，评价：" + dto.getRatingComment() : ""));
        log.setOperatorId(citizenId);
        log.setOperatorName(citizen.getRealName());
        log.setOperatorRole("citizen");
        log.setFromStatus(oldStatus);
        log.setToStatus("已完成");
        workorderLogMapper.insert(log);

        // 记录流程节点：评价
        BizProcessStep step = new BizProcessStep();
        step.setOrderId(order.getId());
        step.setOrderNo(order.getOrderNo());
        step.setStepOrder(4);
        step.setStepName("评价");
        step.setAction("rate");
        step.setOpinion(dto.getRatingComment());
        step.setOperatorId(citizenId);
        step.setOperatorName(citizen != null ? citizen.getRealName() : "市民");
        step.setDeptId(order.getDeptId());
        step.setDeptName(order.getDeptName());
        step.setStatus("completed");
        processStepMapper.insert(step);
    }

    @Override
    public Page<BizWorkorder> pageOrders(int page, int size, String keyword, String status, Long categoryId,
                                          Long districtId, Long deptId, String startDate, String endDate) {
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(BizWorkorder::getTitle, keyword)
                    .or().like(BizWorkorder::getOrderNo, keyword)
                    .or().like(BizWorkorder::getSubmitterName, keyword));
        }
        if (status != null && !status.isEmpty()) wrapper.eq(BizWorkorder::getStatus, status);
        if (categoryId != null) wrapper.eq(BizWorkorder::getCategoryId, categoryId);
        if (districtId != null) wrapper.eq(BizWorkorder::getDistrictId, districtId);
        if (deptId != null) wrapper.eq(BizWorkorder::getDeptId, deptId);
        if (startDate != null && !startDate.isEmpty()) wrapper.ge(BizWorkorder::getCreateTime, startDate + " 00:00:00");
        if (endDate != null && !endDate.isEmpty()) wrapper.le(BizWorkorder::getCreateTime, endDate + " 23:59:59");
        wrapper.orderByDesc(BizWorkorder::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public BizWorkorder getOrderDetail(Long orderId) {
        return getById(orderId);
    }

    @Override
    public List<Map<String, Object>> getOrderLogs(Long orderId) {
        List<BizWorkorderLog> logs = workorderLogMapper.selectList(
                new LambdaQueryWrapper<BizWorkorderLog>()
                        .eq(BizWorkorderLog::getOrderId, orderId)
                        .orderByAsc(BizWorkorderLog::getCreateTime)
        );
        return logs.stream().map(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("action", log.getAction());
            map.put("actionDesc", log.getActionDesc());
            map.put("content", log.getContent());
            map.put("attachUrls", log.getAttachUrls());
            map.put("operatorName", log.getOperatorName());
            map.put("operatorRole", log.getOperatorRole());
            map.put("createTime", log.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    public DashboardVO getDashboard(Long userId) {
        SysUser user = userMapper.selectById(userId);
        DashboardVO vo = new DashboardVO();
        if (user == null) {
            // 用户不存在时返回空数据
            vo.setUserName("未知用户");
            vo.setRoleName("未知");
            vo.setCurrentDate(LocalDate.now().toString());
            vo.setTotalOrders(0);
            vo.setPendingAssign(0);
            vo.setProcessing(0);
            vo.setPendingFeedback(0);
            vo.setCompleted(0);
            vo.setOverdue(0);
            vo.setSatisfactionRate(0.0);
            vo.setTodayNew(0);
            vo.setMonthlyTrend(new java.util.ArrayList<>());
            return vo;
        }
        vo.setUserName(user.getRealName());
        vo.setRoleName(getRoleName(user.getRoleCode()));
        vo.setCurrentDate(LocalDate.now().toString());

        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        switch (user.getRoleCode()) {
            case "citizen" -> wrapper.eq(BizWorkorder::getSubmitterId, userId);
            case "staff" -> wrapper.eq(BizWorkorder::getAssigneeId, userId);
            case "dept_admin", "district_admin" -> {
                if (user.getDeptId() != null) wrapper.eq(BizWorkorder::getDeptId, user.getDeptId());
                if (user.getDistrictId() != null && user.getDeptId() == null)
                    wrapper.eq(BizWorkorder::getDistrictId, user.getDistrictId());
            }
        }

        List<BizWorkorder> allOrders = workorderMapper.selectList(wrapper);
        vo.setTotalOrders(allOrders.size());
        vo.setPendingAssign(allOrders.stream().filter(o -> "待受理".equals(o.getStatus())).count());
        vo.setProcessing(allOrders.stream().filter(o -> "受理中".equals(o.getStatus()) || "审批中".equals(o.getStatus()) || "待办结".equals(o.getStatus())).count());
        vo.setPendingFeedback(allOrders.stream().filter(o -> "已办结".equals(o.getStatus())).count());
        vo.setCompleted(allOrders.stream().filter(o -> "已完成".equals(o.getStatus())).count());
        vo.setOverdue(allOrders.stream().filter(o -> o.getIsOverdue() != null && o.getIsOverdue() == 1).count());

        List<BizWorkorder> ratedOrders = allOrders.stream().filter(o -> o.getRating() != null).toList();
        vo.setSatisfactionRate(ratedOrders.isEmpty() ? 0 :
                Math.round(ratedOrders.stream().filter(o -> o.getRating() >= 4).count() * 10000.0 / ratedOrders.size()) / 100.0);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        vo.setTodayNew(allOrders.stream().filter(o ->
                o.getCreateTime() != null && o.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")).equals(today)).count());

        // 近30天趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 29; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).format(DateTimeFormatter.ofPattern("MM-dd"));
            String dateFull = LocalDate.now().minusDays(i).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            long count = allOrders.stream().filter(o ->
                    o.getCreateTime() != null && o.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")).equals(dateFull)).count();
            trend.add(Map.of("date", date, "count", count));
        }
        vo.setMonthlyTrend(trend);

        // 区分布
        List<Map<String, Object>> districtDist = new ArrayList<>();
        allOrders.stream().collect(Collectors.groupingBy(BizWorkorder::getDistrictName, Collectors.counting()))
                .forEach((name, count) -> districtDist.add(Map.of("name", name != null ? name : "未知", "value", count)));
        vo.setDistrictDistribution(districtDist);

        // 分类分布
        List<Map<String, Object>> categoryDist = new ArrayList<>();
        allOrders.stream().collect(Collectors.groupingBy(BizWorkorder::getCategoryName, Collectors.counting()))
                .forEach((name, count) -> categoryDist.add(Map.of("name", name != null ? name : "未知", "value", count)));
        vo.setCategoryDistribution(categoryDist);

        // 最近工单
        List<BizWorkorder> recentOrders = allOrders.stream()
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .limit(10).toList();
        vo.setRecentOrders(recentOrders.stream().map(o -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", o.getId());
            m.put("orderNo", o.getOrderNo());
            m.put("title", o.getTitle());
            m.put("status", o.getStatus());
            m.put("createTime", o.getCreateTime());
            return m;
        }).collect(Collectors.toList()));

        // 最近公告
        List<SysNotice> notices = noticeMapper.selectList(
                new LambdaQueryWrapper<SysNotice>().eq(SysNotice::getStatus, 1)
                        .orderByDesc(SysNotice::getCreateTime).last("limit 5"));
        vo.setRecentNotices(notices.stream().map(n -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", n.getId());
            m.put("title", n.getTitle());
            m.put("createTime", n.getCreateTime());
            return m;
        }).collect(Collectors.toList()));

        return vo;
    }

    @Override
    public StatisticsVO getStatistics(Long districtId) {
        StatisticsVO vo = new StatisticsVO();
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        if (districtId != null) wrapper.eq(BizWorkorder::getDistrictId, districtId);

        List<BizWorkorder> allOrders = workorderMapper.selectList(wrapper);
        vo.setTotalOrders(allOrders.size());
        vo.setPendingAssign(allOrders.stream().filter(o -> "待受理".equals(o.getStatus())).count());
        vo.setProcessing(allOrders.stream().filter(o -> "受理中".equals(o.getStatus()) || "审批中".equals(o.getStatus()) || "待办结".equals(o.getStatus())).count());
        vo.setPendingFeedback(allOrders.stream().filter(o -> "已办结".equals(o.getStatus())).count());
        vo.setCompleted(allOrders.stream().filter(o -> "已完成".equals(o.getStatus())).count());
        vo.setReturned(allOrders.stream().filter(o -> "已退回".equals(o.getStatus()) || "已驳回".equals(o.getStatus())).count());
        vo.setOverdue(allOrders.stream().filter(o -> o.getIsOverdue() != null && o.getIsOverdue() == 1).count());

        List<BizWorkorder> ratedOrders = allOrders.stream().filter(o -> o.getRating() != null).toList();
        vo.setSatisfactionRate(ratedOrders.isEmpty() ? 0 :
                Math.round(ratedOrders.stream().filter(o -> o.getRating() >= 4).count() * 10000.0 / ratedOrders.size()) / 100.0);
        vo.setCompletionRate(allOrders.isEmpty() ? 0 :
                Math.round(allOrders.stream().filter(o -> "已完成".equals(o.getStatus())).count() * 10000.0 / allOrders.size()) / 100.0);

        // 各区统计
        List<Map<String, Object>> districtStats = new ArrayList<>();
        List<SysDistrict> districts = districtMapper.selectList(null);
        for (SysDistrict d : districts) {
            List<BizWorkorder> districtOrders = districtId == null ?
                    workorderMapper.selectList(new LambdaQueryWrapper<BizWorkorder>().eq(BizWorkorder::getDistrictId, d.getId())) :
                    (d.getId().equals(districtId) ? allOrders : Collections.emptyList());
            if (!districtOrders.isEmpty() || districtId != null) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("districtId", d.getId());
                stat.put("districtName", d.getDistrictName());
                stat.put("total", districtOrders.size());
                stat.put("completed", districtOrders.stream().filter(o -> "已完成".equals(o.getStatus())).count());
                stat.put("processing", districtOrders.stream().filter(o ->
                        "受理中".equals(o.getStatus()) || "审批中".equals(o.getStatus()) || "待办结".equals(o.getStatus())).count());
                stat.put("satisfactionRate", districtOrders.stream().filter(o -> o.getRating() != null).count() > 0 ?
                        Math.round(districtOrders.stream().filter(o -> o.getRating() != null && o.getRating() >= 4).count() * 10000.0 /
                                districtOrders.stream().filter(o -> o.getRating() != null).count()) / 100.0 : 0);
                districtStats.add(stat);
            }
        }
        vo.setDistrictStats(districtStats);

        // 各部门统计
        List<Map<String, Object>> deptStats = new ArrayList<>();
        allOrders.stream().collect(Collectors.groupingBy(BizWorkorder::getDeptName, Collectors.counting()))
                .entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEach(e -> deptStats.add(Map.of("name", e.getKey() != null ? e.getKey() : "未知", "value", e.getValue())));
        vo.setDeptStats(deptStats);

        // 分类统计
        List<Map<String, Object>> categoryStats = new ArrayList<>();
        allOrders.stream().collect(Collectors.groupingBy(BizWorkorder::getCategoryName, Collectors.counting()))
                .forEach((name, count) -> categoryStats.add(Map.of("name", name != null ? name : "未知", "value", count)));
        vo.setCategoryStats(categoryStats);

        // 月度趋势
        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            String month = LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM"));
            long count = allOrders.stream().filter(o -> o.getCreateTime() != null &&
                    o.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM")).equals(month)).count();
            monthlyTrend.add(Map.of("month", month, "count", count));
        }
        vo.setMonthlyTrend(monthlyTrend);

        // 满意度分布
        List<Map<String, Object>> ratingDist = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int r = i;
            long count = ratedOrders.stream().filter(o -> o.getRating() == r).count();
            ratingDist.add(Map.of("rating", r + "星", "count", count));
        }
        vo.setRatingDistribution(ratingDist);

        return vo;
    }

    @Override
    public Page<BizWorkorder> myOrders(Long userId, int page, int size, String status) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        LambdaQueryWrapper<BizWorkorder> wrapper = new LambdaQueryWrapper<>();
        switch (user.getRoleCode()) {
            case "citizen" -> wrapper.eq(BizWorkorder::getSubmitterId, userId);
            case "staff" -> wrapper.eq(BizWorkorder::getAssigneeId, userId);
            case "dept_admin" -> {
                if (user.getDeptId() != null) wrapper.eq(BizWorkorder::getDeptId, user.getDeptId());
            }
            default -> {}
        }
        if (status != null && !status.isEmpty()) wrapper.eq(BizWorkorder::getStatus, status);
        wrapper.orderByDesc(BizWorkorder::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    private String generateOrderNo() {
        return "CD" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") +
                String.format("%04d", (int) (Math.random() * 10000));
    }

    private String getRoleName(String roleCode) {
        return switch (roleCode) {
            case "super_admin" -> "超级管理员";
            case "city_admin" -> "市级管理员";
            case "district_admin" -> "区管理员";
            case "dept_admin" -> "部门管理员";
            case "staff" -> "部门工作人员";
            case "citizen" -> "市民";
            default -> roleCode;
        };
    }
}
