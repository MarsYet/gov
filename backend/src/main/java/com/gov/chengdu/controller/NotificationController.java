package com.gov.chengdu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.SysNotification;
import com.gov.chengdu.mapper.SysNotificationMapper;
import com.gov.chengdu.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息通知控制器 —— 分页、分类筛选、批量操作
 */
@Slf4j
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final SysNotificationMapper notificationMapper;
    private final SecurityUtil securityUtil;

    /**
     * 分页查询通知列表
     * @param category 分类筛选：all/workorder/certificate/complaint/system
     * @param isRead   已读筛选：null=全部 0=未读 1=已读
     */
    @GetMapping("/list")
    public Result<PageResult<SysNotification>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer isRead) {

        Long userId = securityUtil.currentUserId();
        LambdaQueryWrapper<SysNotification> wrapper = new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId);

        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            wrapper.eq(SysNotification::getCategory, category);
        }
        if (isRead != null) {
            wrapper.eq(SysNotification::getIsRead, isRead);
        }

        wrapper.orderByDesc(SysNotification::getCreateTime);
        Page<SysNotification> result = notificationMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, pageSize));
    }

    /** 获取未读数量 */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        Long userId = securityUtil.currentUserId();
        long count = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, 0));
        return Result.ok(count);
    }

    /** 各分类未读数量 */
    @GetMapping("/unread-stats")
    public Result<Map<String, Long>> unreadStats() {
        Long userId = securityUtil.currentUserId();
        long total = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId).eq(SysNotification::getIsRead, 0));
        long workorder = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId).eq(SysNotification::getIsRead, 0).eq(SysNotification::getCategory, "workorder"));
        long certificate = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId).eq(SysNotification::getIsRead, 0).eq(SysNotification::getCategory, "certificate"));
        long complaint = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId).eq(SysNotification::getIsRead, 0).eq(SysNotification::getCategory, "complaint"));
        long system = notificationMapper.selectCount(new LambdaQueryWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId).eq(SysNotification::getIsRead, 0).eq(SysNotification::getCategory, "system"));

        return Result.ok(Map.of(
                "total", total,
                "workorder", workorder,
                "certificate", certificate,
                "complaint", complaint,
                "system", system
        ));
    }

    /** 标记单条已读 */
    @PutMapping("/read/{id}")
    public Result<String> markRead(@PathVariable Long id) {
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getId, id)
                .set(SysNotification::getIsRead, 1));
        return Result.ok();
    }

    /** 批量标记已读 */
    @PutMapping("/read-batch")
    public Result<String> markReadBatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        java.util.List<Integer> idsRaw = (java.util.List<Integer>) body.get("ids");
        if (idsRaw == null || idsRaw.isEmpty()) return Result.fail("ID列表不能为空");
        java.util.List<Long> ids = idsRaw.stream().map(Long::valueOf).toList();
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .in(SysNotification::getId, ids)
                .set(SysNotification::getIsRead, 1));
        return Result.ok();
    }

    /** 全部标记已读 */
    @PutMapping("/read-all")
    public Result<String> markAllRead() {
        Long userId = securityUtil.currentUserId();
        notificationMapper.update(null, new LambdaUpdateWrapper<SysNotification>()
                .eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, 0)
                .set(SysNotification::getIsRead, 1));
        return Result.ok();
    }

    /** 删除通知 */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        notificationMapper.deleteById(id);
        return Result.ok();
    }

    /** 批量删除 */
    @DeleteMapping("/batch")
    public Result<String> deleteBatch(@RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        java.util.List<Integer> idsRaw = (java.util.List<Integer>) body.get("ids");
        if (idsRaw == null || idsRaw.isEmpty()) return Result.fail("ID列表不能为空");
        java.util.List<Long> ids = idsRaw.stream().map(Long::valueOf).toList();
        notificationMapper.deleteBatchIds(ids);
        return Result.ok();
    }
}
