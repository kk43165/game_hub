package com.gamehub.controller;

import com.gamehub.common.result.Result;
import com.gamehub.entity.UserRating;
import com.gamehub.service.BrowseHistoryService;
import com.gamehub.service.FavoriteService;
import com.gamehub.service.RatingService;
import com.gamehub.service.UserService;
import com.gamehub.vo.GameVO;
import com.gamehub.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 用户 Controller
 */
@RestController
@RequestMapping("/user")
@Api(tags = "用户中心")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final FavoriteService favoriteService;
    private final RatingService ratingService;
    private final BrowseHistoryService historyService;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    @ApiOperation("获取当前用户信息")
    public Result<LoginVO> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getUserById(userId));
    }

    // ============ 收藏 ============

    @PostMapping("/favorites/{gameId}")
    @ApiOperation("收藏游戏")
    public Result<Object> addFavorite(HttpServletRequest request, @PathVariable Long gameId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.addFavorite(userId, gameId);
        return Result.success("收藏成功");
    }

    @DeleteMapping("/favorites/{gameId}")
    @ApiOperation("取消收藏")
    public Result<Object> removeFavorite(HttpServletRequest request, @PathVariable Long gameId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.removeFavorite(userId, gameId);
        return Result.success("取消收藏成功");
    }

    @GetMapping("/favorites")
    @ApiOperation("获取收藏列表")
    public Result<List<GameVO>> getFavorites(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.getUserFavorites(userId, pageNum, pageSize));
    }

    @GetMapping("/favorites/check/{gameId}")
    @ApiOperation("检查是否已收藏")
    public Result<Boolean> checkFavorite(HttpServletRequest request, @PathVariable Long gameId) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.isFavorited(userId, gameId));
    }

    // ============ 评分 ============

    @PostMapping("/ratings/{gameId}")
    @ApiOperation("评分游戏")
    public Result<Object> rateGame(
            HttpServletRequest request,
            @PathVariable Long gameId,
            @RequestBody com.gamehub.dto.RatingRequest ratingRequest) {
        Long userId = (Long) request.getAttribute("userId");
        ratingService.rate(userId, gameId, ratingRequest);
        return Result.success("评分成功");
    }

    @GetMapping("/ratings/{gameId}")
    @ApiOperation("获取对某游戏的评分")
    public Result<UserRating> getMyRating(HttpServletRequest request, @PathVariable Long gameId) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(ratingService.getUserRating(userId, gameId));
    }

    @GetMapping("/ratings")
    @ApiOperation("获取我的评分列表")
    public Result<List<UserRating>> getMyRatings(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(ratingService.getUserRatings(userId));
    }

    // ============ 浏览历史 ============

    @PostMapping("/history/{gameId}")
    @ApiOperation("记录浏览")
    public Result<Object> recordHistory(HttpServletRequest request, @PathVariable Long gameId) {
        Long userId = (Long) request.getAttribute("userId");
        historyService.record(userId, gameId);
        return Result.success();
    }

    @GetMapping("/history")
    @ApiOperation("获取最近浏览记录")
    public Result<List<GameVO>> getHistory(
            HttpServletRequest request,
            @RequestParam(defaultValue = "20") int limit) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(historyService.getRecentHistory(userId, limit));
    }
}
