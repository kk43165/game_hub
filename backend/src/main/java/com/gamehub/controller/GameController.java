package com.gamehub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamehub.common.result.Result;
import com.gamehub.entity.Game;
import com.gamehub.mapper.GameMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 游戏 Controller
 */
@RestController
@RequestMapping("/games")
@Api(tags = "游戏管理")
@RequiredArgsConstructor
public class GameController {

    private final GameMapper gameMapper;

    /**
     * 游戏列表（分页+筛选）
     */
    @GetMapping
    @ApiOperation("获取游戏列表（分页）")
    public Result<Page<Game>> list(
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页条数") @RequestParam(defaultValue = "20") Integer pageSize,
            @ApiParam("关键词") @RequestParam(required = false) String keyword,
            @ApiParam("类型") @RequestParam(required = false) String genre,
            @ApiParam("排序字段") @RequestParam(defaultValue = "metacritic") String sortField,
            @ApiParam("排序方向") @RequestParam(defaultValue = "desc") String sortOrder) {

        Page<Game> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(Game::getName, keyword);
        }

        // 类型筛选
        if (StringUtils.isNotBlank(genre)) {
            wrapper.like(Game::getGenres, genre);
        }

        // 排序（使用 last 拼接原生 SQL，防止注入）
        String safeSortField = sortField.matches("^[a-zA-Z_]+$") ? sortField : "metacritic";
        String safeSortOrder = "asc".equalsIgnoreCase(sortOrder) ? "ASC" : "DESC";
        wrapper.last("ORDER BY " + safeSortField + " " + safeSortOrder);

        return Result.success(gameMapper.selectPage(page, wrapper));
    }

    /**
     * 游戏详情
     */
    @GetMapping("/{id}")
    @ApiOperation("获取游戏详情")
    public Result<Game> detail(@PathVariable Long id) {
        Game game = gameMapper.selectById(id);
        if (game == null) {
            return Result.error("游戏不存在");
        }
        return Result.success(game);
    }

    /**
     * 搜索游戏
     */
    @GetMapping("/search")
    @ApiOperation("搜索游戏")
    public Result<List<Game>> search(@RequestParam String keyword) {
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Game::getName, keyword)
                .last("LIMIT 20");
        return Result.success(gameMapper.selectList(wrapper));
    }

    /**
     * Top N 高分游戏
     */
    @GetMapping("/top")
    @ApiOperation("获取 Top N 高分游戏")
    public Result<List<Game>> top(@RequestParam(defaultValue = "10") Integer limit) {
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(Game::getMetacritic)
                .orderByDesc(Game::getMetacritic)
                .last("LIMIT " + limit);
        return Result.success(gameMapper.selectList(wrapper));
    }

    /**
     * 数据分析 - 类型分布
     */
    @GetMapping("/analytics/genre-distribution")
    @ApiOperation("游戏类型分布统计")
    public Result<List<Map<String, Object>>> genreDistribution() {
        return Result.success(gameMapper.countByGenre());
    }

    /**
     * 数据分析 - 评分分布
     */
    @GetMapping("/analytics/rating-distribution")
    @ApiOperation("游戏评分分布统计")
    public Result<List<Map<String, Object>>> ratingDistribution() {
        return Result.success(gameMapper.countByScoreRange());
    }

    /**
     * 数据分析 - 年度趋势
     */
    @GetMapping("/analytics/yearly-trend")
    @ApiOperation("游戏年度发布趋势")
    public Result<List<Map<String, Object>>> yearlyTrend() {
        return Result.success(gameMapper.countByYear());
    }

    /**
     * 数据分析 - 平台分布
     */
    @GetMapping("/analytics/platform-distribution")
    @ApiOperation("游戏平台分布统计")
    public Result<List<Map<String, Object>>> platformDistribution() {
        return Result.success(gameMapper.countByPlatform());
    }

    /**
     * 数据分析 - 价格分布
     */
    @GetMapping("/analytics/price-distribution")
    @ApiOperation("游戏价格区间分布统计")
    public Result<List<Map<String, Object>>> priceDistribution() {
        return Result.success(gameMapper.countByPriceRange());
    }
}
