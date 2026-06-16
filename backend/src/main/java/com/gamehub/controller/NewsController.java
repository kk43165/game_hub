package com.gamehub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamehub.common.result.Result;
import com.gamehub.entity.News;
import com.gamehub.mapper.NewsMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * 资讯 Controller
 */
@RestController
@RequestMapping("/news")
@Api(tags = "游戏资讯")
@RequiredArgsConstructor
public class NewsController {

    private final NewsMapper newsMapper;

    @GetMapping
    @ApiOperation("资讯列表（分页+分类筛选）")
    public Result<Page<News>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String category) {

        Page<News> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(category)) {
            wrapper.eq(News::getCategory, category);
        }
        wrapper.orderByDesc(News::getPublishTime);

        return Result.success(newsMapper.selectPage(page, wrapper));
    }

    @GetMapping("/{id}")
    @ApiOperation("资讯详情")
    public Result<News> detail(@PathVariable Long id) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            return Result.error("资讯不存在");
        }
        return Result.success(news);
    }

    @GetMapping("/search")
    @ApiOperation("资讯搜索")
    public Result<Page<News>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<News> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(News::getTitle, keyword)
                .or()
                .like(News::getContent, keyword)
                .orderByDesc(News::getPublishTime);

        return Result.success(newsMapper.selectPage(page, wrapper));
    }
}
