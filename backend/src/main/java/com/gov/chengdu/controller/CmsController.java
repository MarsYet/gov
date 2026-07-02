package com.gov.chengdu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.annotation.OperationLog;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.CmsArticle;
import com.gov.chengdu.entity.CmsArticleAttachment;
import com.gov.chengdu.entity.CmsColumn;
import com.gov.chengdu.mapper.CmsArticleAttachmentMapper;
import com.gov.chengdu.mapper.CmsArticleMapper;
import com.gov.chengdu.mapper.CmsColumnMapper;
import com.gov.chengdu.security.SecurityUtil;
import com.gov.chengdu.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/cms")
@RequiredArgsConstructor
public class CmsController {

    private final CmsColumnMapper columnMapper;
    private final CmsArticleMapper articleMapper;
    private final CmsArticleAttachmentMapper attachmentMapper;
    private final SecurityUtil securityUtil;

    // ============================================================
    // ============ 前台公开接口（无需登录） ============
    // ============================================================

    /**
     * 获取启用的栏目列表（前台）
     */
    @GetMapping("/columns")
    public Result<List<CmsColumn>> publicColumns() {
        LambdaQueryWrapper<CmsColumn> wrapper = new LambdaQueryWrapper<CmsColumn>()
                .eq(CmsColumn::getStatus, 1)
                .orderByAsc(CmsColumn::getSortOrder)
                .orderByAsc(CmsColumn::getId);
        List<CmsColumn> columns = columnMapper.selectList(wrapper);
        // 统计每个栏目下已发布文章数量
        for (CmsColumn c : columns) {
            Long count = articleMapper.selectCount(new LambdaQueryWrapper<CmsArticle>()
                    .eq(CmsArticle::getColumnId, c.getId())
                    .eq(CmsArticle::getStatus, "published"));
            c.setArticleCount(count);
        }
        return Result.ok(columns);
    }

    /**
     * 前台分页查询已发布文章
     */
    @GetMapping("/articles")
    public Result<PageResult<CmsArticle>> publicArticles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long columnId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String sort) {

        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(columnId, keyword, deptName, startDate, endDate);
        // 排序
        if ("hot".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(CmsArticle::getViewCount);
        } else if ("recommend".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(CmsArticle::getIsRecommend).orderByDesc(CmsArticle::getPublishTime);
        } else {
            // 默认按置顶+优先级+发布时间
            wrapper.orderByDesc(CmsArticle::getIsTop)
                    .orderByDesc(CmsArticle::getPriority)
                    .orderByDesc(CmsArticle::getPublishTime);
        }

        Page<CmsArticle> result = articleMapper.selectPage(new Page<>(page, pageSize), wrapper);
        // 清除正文（列表只返回摘要）
        result.getRecords().forEach(a -> a.setContent(null));
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, pageSize));
    }

    /**
     * 首页推荐/展示文章
     */
    @GetMapping("/articles/home")
    public Result<List<CmsArticle>> homeArticles(
            @RequestParam(defaultValue = "8") Integer limit) {
        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(null, null, null, null, null)
                .eq(CmsArticle::getIsHomeShow, 1)
                .orderByDesc(CmsArticle::getIsTop)
                .orderByDesc(CmsArticle::getPriority)
                .orderByDesc(CmsArticle::getPublishTime)
                .last("limit " + Math.min(limit, 20));
        List<CmsArticle> list = articleMapper.selectList(wrapper);
        list.forEach(a -> a.setContent(null));
        return Result.ok(list);
    }

    /**
     * 置顶文章
     */
    @GetMapping("/articles/top")
    public Result<List<CmsArticle>> topArticles(
            @RequestParam(defaultValue = "5") Integer limit) {
        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(null, null, null, null, null)
                .eq(CmsArticle::getIsTop, 1)
                .orderByDesc(CmsArticle::getPublishTime)
                .last("limit " + Math.min(limit, 20));
        List<CmsArticle> list = articleMapper.selectList(wrapper);
        list.forEach(a -> a.setContent(null));
        return Result.ok(list);
    }

    /**
     * 热门文章
     */
    @GetMapping("/articles/hot")
    public Result<List<CmsArticle>> hotArticles(
            @RequestParam(defaultValue = "10") Integer limit) {
        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(null, null, null, null, null)
                .orderByDesc(CmsArticle::getViewCount)
                .last("limit " + Math.min(limit, 20));
        List<CmsArticle> list = articleMapper.selectList(wrapper);
        list.forEach(a -> a.setContent(null));
        return Result.ok(list);
    }

    /**
     * 推荐文章
     */
    @GetMapping("/articles/recommend")
    public Result<List<CmsArticle>> recommendArticles(
            @RequestParam(defaultValue = "10") Integer limit) {
        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(null, null, null, null, null)
                .eq(CmsArticle::getIsRecommend, 1)
                .orderByDesc(CmsArticle::getPublishTime)
                .last("limit " + Math.min(limit, 20));
        List<CmsArticle> list = articleMapper.selectList(wrapper);
        list.forEach(a -> a.setContent(null));
        return Result.ok(list);
    }

    /**
     * 轮播文章
     */
    @GetMapping("/articles/carousel")
    public Result<List<CmsArticle>> carouselArticles() {
        LambdaQueryWrapper<CmsArticle> wrapper = buildPublicWrapper(null, null, null, null, null)
                .eq(CmsArticle::getIsCarousel, 1)
                .orderByDesc(CmsArticle::getPriority)
                .orderByDesc(CmsArticle::getPublishTime)
                .last("limit 5");
        List<CmsArticle> list = articleMapper.selectList(wrapper);
        list.forEach(a -> a.setContent(null));
        return Result.ok(list);
    }

    /**
     * 文章详情（自动增加浏览量）
     */
    @GetMapping("/article/{id}")
    public Result<CmsArticle> publicDetail(@PathVariable Long id) {
        CmsArticle article = articleMapper.selectById(id);
        if (article == null || !"published".equals(article.getStatus())) {
            return Result.fail("文章不存在或未发布");
        }
        // 浏览量+1
        articleMapper.update(null, new LambdaUpdateWrapper<CmsArticle>()
                .eq(CmsArticle::getId, id)
                .setSql("view_count = view_count + 1"));
        article.setViewCount((article.getViewCount() == null ? 0 : article.getViewCount()) + 1);

        // 加载附件
        List<CmsArticleAttachment> attachments = attachmentMapper.selectList(
                new LambdaQueryWrapper<CmsArticleAttachment>()
                        .eq(CmsArticleAttachment::getArticleId, id)
                        .orderByAsc(CmsArticleAttachment::getSortOrder));
        article.setAttachments(attachments);

        // 上一篇
        CmsArticle prev = articleMapper.selectOne(new LambdaQueryWrapper<CmsArticle>()
                .eq(CmsArticle::getStatus, "published")
                .eq(CmsArticle::getColumnId, article.getColumnId())
                .lt(CmsArticle::getId, id)
                .orderByDesc(CmsArticle::getId).last("limit 1"));
        article.setPrev(prev);
        // 下一篇
        CmsArticle next = articleMapper.selectOne(new LambdaQueryWrapper<CmsArticle>()
                .eq(CmsArticle::getStatus, "published")
                .eq(CmsArticle::getColumnId, article.getColumnId())
                .gt(CmsArticle::getId, id)
                .orderByAsc(CmsArticle::getId).last("limit 1"));
        article.setNext(next);
        return Result.ok(article);
    }

    /**
     * 增加附件下载次数
     */
    @PutMapping("/attachment/{id}/download")
    public Result<String> incDownload(@PathVariable Long id) {
        attachmentMapper.update(null, new LambdaUpdateWrapper<CmsArticleAttachment>()
                .eq(CmsArticleAttachment::getId, id)
                .setSql("download_count = download_count + 1"));
        return Result.ok();
    }

    // ============================================================
    // ============ 后台管理接口（需要登录） ============
    // ============================================================

    /**
     * 后台栏目列表（含停用）
     */
    @GetMapping("/admin/columns")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<List<CmsColumn>> adminColumns() {
        List<CmsColumn> columns = columnMapper.selectList(new LambdaQueryWrapper<CmsColumn>()
                .orderByAsc(CmsColumn::getSortOrder).orderByAsc(CmsColumn::getId));
        for (CmsColumn c : columns) {
            Long count = articleMapper.selectCount(new LambdaQueryWrapper<CmsArticle>()
                    .eq(CmsArticle::getColumnId, c.getId()));
            c.setArticleCount(count);
        }
        return Result.ok(columns);
    }

    /**
     * 新增栏目
     */
    @OperationLog(module = "政务公开-栏目", action = "新增栏目")
    @PostMapping("/admin/column")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> createColumn(@RequestBody CmsColumn column) {
        if (column.getSortOrder() == null) column.setSortOrder(0);
        if (column.getStatus() == null) column.setStatus(1);
        columnMapper.insert(column);
        return Result.ok("新增成功");
    }

    /**
     * 修改栏目
     */
    @OperationLog(module = "政务公开-栏目", action = "编辑栏目")
    @PutMapping("/admin/column")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> updateColumn(@RequestBody CmsColumn column) {
        columnMapper.updateById(column);
        return Result.ok("更新成功");
    }

    /**
     * 删除栏目
     */
    @OperationLog(module = "政务公开-栏目", action = "删除栏目")
    @DeleteMapping("/admin/column/{id}")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> deleteColumn(@PathVariable Long id) {
        Long count = articleMapper.selectCount(new LambdaQueryWrapper<CmsArticle>()
                .eq(CmsArticle::getColumnId, id));
        if (count > 0) return Result.fail("该栏目下存在文章，无法删除");
        columnMapper.deleteById(id);
        return Result.ok("删除成功");
    }

    /**
     * 栏目排序（批量更新 sortOrder）
     */
    @OperationLog(module = "政务公开-栏目", action = "栏目排序")
    @PutMapping("/admin/column/sort")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> sortColumns(@RequestBody List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            columnMapper.update(null, new LambdaUpdateWrapper<CmsColumn>()
                    .eq(CmsColumn::getId, ids.get(i))
                    .set(CmsColumn::getSortOrder, i + 1));
        }
        return Result.ok();
    }

    /**
     * 后台文章分页（含草稿/审核中等）
     */
    @GetMapping("/admin/articles")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<PageResult<CmsArticle>> adminArticles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long columnId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        UserPrincipal user = securityUtil.currentUser();
        LambdaQueryWrapper<CmsArticle> wrapper = new LambdaQueryWrapper<>();
        if (columnId != null) wrapper.eq(CmsArticle::getColumnId, columnId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(CmsArticle::getTitle, keyword)
                    .or().like(CmsArticle::getSummary, keyword));
        }
        if (status != null && !status.trim().isEmpty()) wrapper.eq(CmsArticle::getStatus, status);
        if (deptName != null && !deptName.trim().isEmpty()) wrapper.like(CmsArticle::getDeptName, deptName);
        if (startDate != null && !startDate.trim().isEmpty()) wrapper.ge(CmsArticle::getPublishTime, startDate + " 00:00:00");
        if (endDate != null && !endDate.trim().isEmpty()) wrapper.le(CmsArticle::getPublishTime, endDate + " 23:59:59");

        // 权限隔离：非管理员只能管理本部门文章
        if (user != null && !"super_admin".equals(user.getRoleCode()) && !"city_admin".equals(user.getRoleCode())) {
            if (user.getRoleCode().equals("district_admin") || user.getRoleCode().equals("dept_admin") || user.getRoleCode().equals("staff")) {
                // 通过部门名称匹配（简化处理，按 authorId 或 deptName）
                // district_admin 看本区，dept_admin/staff 看本部门
                // 此处简化：所有非超管/市管都只看自己创建的文章
                wrapper.eq(CmsArticle::getAuthorId, user.getUserId());
            }
        }

        wrapper.orderByDesc(CmsArticle::getIsTop)
                .orderByDesc(CmsArticle::getPriority)
                .orderByDesc(CmsArticle::getCreateTime);
        Page<CmsArticle> result = articleMapper.selectPage(new Page<>(page, pageSize), wrapper);
        result.getRecords().forEach(a -> a.setContent(null));
        return Result.ok(PageResult.of(result.getTotal(), result.getRecords()).page(page, pageSize));
    }

    /**
     * 文章详情（后台）
     */
    @GetMapping("/admin/article/{id}")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<CmsArticle> adminDetail(@PathVariable Long id) {
        CmsArticle article = articleMapper.selectById(id);
        if (article == null) return Result.fail("文章不存在");
        List<CmsArticleAttachment> attachments = attachmentMapper.selectList(
                new LambdaQueryWrapper<CmsArticleAttachment>()
                        .eq(CmsArticleAttachment::getArticleId, id)
                        .orderByAsc(CmsArticleAttachment::getSortOrder));
        article.setAttachments(attachments);
        return Result.ok(article);
    }

    /**
     * 发布文章
     */
    @OperationLog(module = "政务公开-文章", action = "发布文章")
    @PostMapping("/admin/article")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<String> createArticle(@RequestBody CmsArticle article) {
        UserPrincipal user = securityUtil.currentUser();
        if (user != null) {
            article.setAuthorId(user.getUserId());
            article.setAuthorName(user.getRealName());
        }
        // 栏目名称回填
        if (article.getColumnId() != null) {
            CmsColumn column = columnMapper.selectById(article.getColumnId());
            if (column != null) article.setColumnName(column.getColumnName());
        }
        if (article.getStatus() == null) article.setStatus("draft");
        if ("published".equals(article.getStatus()) && article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        if (article.getViewCount() == null) article.setViewCount(0);
        if (article.getIsTop() == null) article.setIsTop(0);
        if (article.getIsRecommend() == null) article.setIsRecommend(0);
        if (article.getIsHot() == null) article.setIsHot(0);
        if (article.getIsHomeShow() == null) article.setIsHomeShow(1);
        if (article.getIsCarousel() == null) article.setIsCarousel(0);
        if (article.getPriority() == null) article.setPriority(0);
        articleMapper.insert(article);
        // 保存附件
        saveAttachments(article);
        return Result.ok("发布成功");
    }

    /**
     * 修改文章
     */
    @OperationLog(module = "政务公开-文章", action = "编辑文章")
    @PutMapping("/admin/article")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<String> updateArticle(@RequestBody CmsArticle article) {
        if (article.getColumnId() != null) {
            CmsColumn column = columnMapper.selectById(article.getColumnId());
            if (column != null) article.setColumnName(column.getColumnName());
        }
        if ("published".equals(article.getStatus()) && article.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        articleMapper.updateById(article);
        // 重新保存附件
        if (article.getAttachments() != null) {
            attachmentMapper.delete(new LambdaQueryWrapper<CmsArticleAttachment>()
                    .eq(CmsArticleAttachment::getArticleId, article.getId()));
            saveAttachments(article);
        }
        return Result.ok("更新成功");
    }

    /**
     * 删除文章
     */
    @OperationLog(module = "政务公开-文章", action = "删除文章")
    @DeleteMapping("/admin/article/{id}")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin','dept_admin','staff')")
    public Result<String> deleteArticle(@PathVariable Long id) {
        articleMapper.deleteById(id);
        attachmentMapper.delete(new LambdaQueryWrapper<CmsArticleAttachment>()
                .eq(CmsArticleAttachment::getArticleId, id));
        return Result.ok("删除成功");
    }

    /**
     * 切换置顶
     */
    @OperationLog(module = "政务公开-文章", action = "切换置顶")
    @PutMapping("/admin/article/{id}/top")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> toggleTop(@PathVariable Long id) {
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        a.setIsTop(a.getIsTop() == 1 ? 0 : 1);
        articleMapper.updateById(a);
        return Result.ok(a.getIsTop() == 1 ? "已置顶" : "已取消置顶");
    }

    /**
     * 切换推荐
     */
    @OperationLog(module = "政务公开-文章", action = "切换推荐")
    @PutMapping("/admin/article/{id}/recommend")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> toggleRecommend(@PathVariable Long id) {
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        a.setIsRecommend(a.getIsRecommend() == 1 ? 0 : 1);
        articleMapper.updateById(a);
        return Result.ok(a.getIsRecommend() == 1 ? "已推荐" : "已取消推荐");
    }

    /**
     * 切换首页显示
     */
    @OperationLog(module = "政务公开-文章", action = "切换首页显示")
    @PutMapping("/admin/article/{id}/home-show")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> toggleHomeShow(@PathVariable Long id) {
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        a.setIsHomeShow(a.getIsHomeShow() == 1 ? 0 : 1);
        articleMapper.updateById(a);
        return Result.ok(a.getIsHomeShow() == 1 ? "已显示" : "已隐藏");
    }

    /**
     * 切换轮播
     */
    @OperationLog(module = "政务公开-文章", action = "切换轮播")
    @PutMapping("/admin/article/{id}/carousel")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> toggleCarousel(@PathVariable Long id) {
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        a.setIsCarousel(a.getIsCarousel() == 1 ? 0 : 1);
        articleMapper.updateById(a);
        return Result.ok(a.getIsCarousel() == 1 ? "已设为轮播" : "已取消轮播");
    }

    /**
     * 切换热门
     */
    @OperationLog(module = "政务公开-文章", action = "切换热门")
    @PutMapping("/admin/article/{id}/hot")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> toggleHot(@PathVariable Long id) {
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        a.setIsHot(a.getIsHot() == 1 ? 0 : 1);
        articleMapper.updateById(a);
        return Result.ok(a.getIsHot() == 1 ? "已设为热门" : "已取消热门");
    }

    /**
     * 更新优先级
     */
    @PutMapping("/admin/article/{id}/priority")
    @PreAuthorize("hasAnyRole('super_admin','city_admin')")
    public Result<String> updatePriority(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer priority = body.get("priority");
        if (priority == null) return Result.fail("优先级不能为空");
        articleMapper.update(null, new LambdaUpdateWrapper<CmsArticle>()
                .eq(CmsArticle::getId, id).set(CmsArticle::getPriority, priority));
        return Result.ok();
    }

    /**
     * 发布/审核文章
     */
    @OperationLog(module = "政务公开-文章", action = "审核发布文章")
    @PutMapping("/admin/article/{id}/audit")
    @PreAuthorize("hasAnyRole('super_admin','city_admin','district_admin')")
    public Result<String> auditArticle(@PathVariable Long id, @RequestBody Map<String, String> body) {
        log.info("AUDIT id={} body={}", id, body);
        CmsArticle a = articleMapper.selectById(id);
        if (a == null) return Result.fail("文章不存在");
        String status = body.get("status");
        if (status == null) return Result.fail("状态不能为空");
        a.setStatus(status);
        if ("rejected".equals(status)) {
            a.setAuditRemark(body.get("remark"));
        } else if ("published".equals(status)) {
            if (a.getPublishTime() == null) a.setPublishTime(LocalDateTime.now());
        }
        articleMapper.updateById(a);
        return Result.ok("操作成功");
    }

    // ============================================================
    // ============ 私有辅助方法 ============
    // ============================================================

    private LambdaQueryWrapper<CmsArticle> buildPublicWrapper(Long columnId, String keyword, String deptName,
                                                              String startDate, String endDate) {
        LambdaQueryWrapper<CmsArticle> wrapper = new LambdaQueryWrapper<CmsArticle>()
                .eq(CmsArticle::getStatus, "published");
        if (columnId != null) wrapper.eq(CmsArticle::getColumnId, columnId);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(CmsArticle::getTitle, keyword)
                    .or().like(CmsArticle::getSummary, keyword)
                    .or().like(CmsArticle::getTags, keyword));
        }
        if (deptName != null && !deptName.trim().isEmpty()) wrapper.like(CmsArticle::getDeptName, deptName);
        if (startDate != null && !startDate.trim().isEmpty()) wrapper.ge(CmsArticle::getPublishTime, startDate + " 00:00:00");
        if (endDate != null && !endDate.trim().isEmpty()) wrapper.le(CmsArticle::getPublishTime, endDate + " 23:59:59");
        return wrapper;
    }

    private void saveAttachments(CmsArticle article) {
        List<CmsArticleAttachment> attachments = article.getAttachments();
        if (attachments == null || attachments.isEmpty()) return;
        int order = 1;
        for (CmsArticleAttachment att : attachments) {
            att.setId(null);
            att.setArticleId(article.getId());
            if (att.getSortOrder() == null) att.setSortOrder(order++);
            if (att.getDownloadCount() == null) att.setDownloadCount(0);
            attachmentMapper.insert(att);
        }
    }
}
