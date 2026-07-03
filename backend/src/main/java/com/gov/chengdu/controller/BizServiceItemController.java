
package com.gov.chengdu.controller;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gov.chengdu.common.PageResult;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.BizServiceItem;
import com.gov.chengdu.service.BizServiceItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service-item")
@RequiredArgsConstructor
public class BizServiceItemController {

    private final BizServiceItemService bizServiceItemService;

    /**
     * 分页查询事项列表
     */
    @GetMapping("/list")
    public Result<PageResult<BizServiceItem>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String serviceType,
            @RequestParam(required = false) String targetAudience,
            @RequestParam(required = false) String deptName,
            @RequestParam(required = false) String themeTag) {

        Page<BizServiceItem> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<BizServiceItem> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(BizServiceItem::getCategoryId, categoryId);
        }

        if (serviceType != null && !serviceType.trim().isEmpty()) {
            wrapper.eq(BizServiceItem::getServiceType, serviceType);
        }

        if (targetAudience != null && !targetAudience.trim().isEmpty()) {
            wrapper.eq(BizServiceItem::getTargetAudience, targetAudience);
        }

        if (deptName != null && !deptName.trim().isEmpty()) {
            wrapper.eq(BizServiceItem::getDeptName, deptName);
        }

        if (themeTag != null && !themeTag.trim().isEmpty()) {
            wrapper.eq(BizServiceItem::getThemeTag, themeTag);
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(BizServiceItem::getItemName, keyword)
                   .or()
                   .like(BizServiceItem::getDescription, keyword);
        }

        wrapper.eq(BizServiceItem::getStatus, 1)
               .orderByAsc(BizServiceItem::getSortOrder)
               .orderByDesc(BizServiceItem::getCreateTime);

        Page<BizServiceItem> result = bizServiceItemService.page(pageParam, wrapper);

        PageResult<BizServiceItem> pageResult = PageResult.of(result.getTotal(), result.getRecords());
        pageResult.setPage(result.getCurrent());
        pageResult.setPageSize(result.getSize());

        return Result.ok(pageResult);
    }

    /**
     * 根据分类ID查询事项列表（不分页）
     */
    @GetMapping("/listByCategory/{categoryId}")
    @Cacheable(value = "service", key = "'category:' + #categoryId")
    public Result<List<BizServiceItem>> listByCategory(@PathVariable Long categoryId) {
        LambdaQueryWrapper<BizServiceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizServiceItem::getCategoryId, categoryId)
               .eq(BizServiceItem::getStatus, 1)
               .orderByAsc(BizServiceItem::getSortOrder);

        List<BizServiceItem> list = bizServiceItemService.list(wrapper);
        return Result.ok(list);
    }

    /**
     * 查询事项详情
     */
    @GetMapping("/{id}")
    @Cacheable(value = "service", key = "'item:' + #id")
    public Result<BizServiceItem> getById(@PathVariable Long id) {
        BizServiceItem item = bizServiceItemService.getById(id);
        if (item == null) {
            return Result.fail("事项不存在");
        }
        return Result.ok(item);
    }

    /**
     * 查询所有事项分类（带事项数量）
     */
    @GetMapping("/categories")
    @Cacheable(value = "service", key = "'categories'")
    public Result<List<BizServiceItem>> categories() {
        // 这里简化处理，返回分类列表
        // 实际应该关联 sys_category 表
        return Result.ok(bizServiceItemService.list());
    }
}
