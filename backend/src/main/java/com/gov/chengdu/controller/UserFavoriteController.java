package com.gov.chengdu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gov.chengdu.common.Result;
import com.gov.chengdu.entity.BizUserFavorite;
import com.gov.chengdu.mapper.BizUserFavoriteMapper;
import com.gov.chengdu.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户收藏事项 Controller
 */
@RestController
@RequestMapping("/user/favorite")
@RequiredArgsConstructor
public class UserFavoriteController {

    private final BizUserFavoriteMapper favoriteMapper;
    private final JwtUtil jwtUtil;

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserId(token);
    }

    /**
     * 查询当前用户收藏的事项列表（含事项详情）
     */
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(HttpServletRequest request) {
        Long userId = getUserId(request);
        List<Map<String, Object>> list = favoriteMapper.selectFavoriteItems(userId);
        return Result.ok(list);
    }

    /**
     * 检查是否已收藏某事项
     */
    @GetMapping("/check/{itemId}")
    public Result<Boolean> check(@PathVariable Long itemId, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<BizUserFavorite>()
                        .eq(BizUserFavorite::getUserId, userId)
                        .eq(BizUserFavorite::getItemId, itemId)
        );
        return Result.ok(count > 0);
    }

    /**
     * 收藏事项
     */
    @PostMapping("/{itemId}")
    public Result<String> add(@PathVariable Long itemId, HttpServletRequest request) {
        Long userId = getUserId(request);
        // 检查是否已收藏
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<BizUserFavorite>()
                        .eq(BizUserFavorite::getUserId, userId)
                        .eq(BizUserFavorite::getItemId, itemId)
        );
        if (count > 0) {
            return Result.ok("已收藏");
        }
        BizUserFavorite favorite = new BizUserFavorite();
        favorite.setUserId(userId);
        favorite.setItemId(itemId);
        favoriteMapper.insert(favorite);
        return Result.ok("收藏成功");
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{itemId}")
    public Result<String> remove(@PathVariable Long itemId, HttpServletRequest request) {
        Long userId = getUserId(request);
        favoriteMapper.delete(
                new LambdaQueryWrapper<BizUserFavorite>()
                        .eq(BizUserFavorite::getUserId, userId)
                        .eq(BizUserFavorite::getItemId, itemId)
        );
        return Result.ok("取消收藏");
    }

    /**
     * 切换收藏状态（收藏/取消收藏）
     */
    @PostMapping("/toggle/{itemId}")
    public Result<Map<String, Object>> toggle(@PathVariable Long itemId, HttpServletRequest request) {
        Long userId = getUserId(request);
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<BizUserFavorite>()
                        .eq(BizUserFavorite::getUserId, userId)
                        .eq(BizUserFavorite::getItemId, itemId)
        );
        boolean favorited;
        if (count > 0) {
            favoriteMapper.delete(
                    new LambdaQueryWrapper<BizUserFavorite>()
                            .eq(BizUserFavorite::getUserId, userId)
                            .eq(BizUserFavorite::getItemId, itemId)
            );
            favorited = false;
        } else {
            BizUserFavorite favorite = new BizUserFavorite();
            favorite.setUserId(userId);
            favorite.setItemId(itemId);
            favoriteMapper.insert(favorite);
            favorited = true;
        }
        return Result.ok(Map.of("favorited", favorited));
    }

    /**
     * 获取用户收藏总数
     */
    @GetMapping("/count")
    public Result<Long> count(HttpServletRequest request) {
        Long userId = getUserId(request);
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<BizUserFavorite>()
                        .eq(BizUserFavorite::getUserId, userId)
        );
        return Result.ok(count);
    }
}
