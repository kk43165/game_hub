package com.gamehub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamehub.common.result.Result;
import com.gamehub.entity.Game;
import com.gamehub.entity.News;
import com.gamehub.entity.User;
import com.gamehub.mapper.GameMapper;
import com.gamehub.mapper.NewsMapper;
import com.gamehub.mapper.UserMapper;
import com.gamehub.service.AdminService;
import com.gamehub.service.TianApiService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * 后台管理 Controller
 * 所有接口需要管理员权限（AdminInterceptor）
 */
@RestController
@RequestMapping("/admin")
@Api(tags = "后台管理")
@RequiredArgsConstructor
public class AdminController {

    private final GameMapper gameMapper;
    private final UserMapper userMapper;
    private final NewsMapper newsMapper;
    private final AdminService adminService;
    private final TianApiService tianApiService;

    // ============ 数据概览 ============

    @GetMapping("/dashboard")
    @ApiOperation("数据概览看板")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(adminService.getDashboardStats());
    }

    // ============ 游戏管理 ============

    @GetMapping("/games")
    @ApiOperation("游戏管理列表")
    public Result<Page<Game>> gameList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword) {

        Page<Game> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(Game::getName, keyword);
        }
        wrapper.orderByDesc(Game::getMetacritic);
        return Result.success(gameMapper.selectPage(page, wrapper));
    }

    @GetMapping("/games/{id}")
    @ApiOperation("游戏详情")
    public Result<Game> gameDetail(@PathVariable Long id) {
        Game game = gameMapper.selectById(id);
        if (game == null) return Result.error("游戏不存在");
        return Result.success(game);
    }

    @PostMapping("/games")
    @ApiOperation("新增游戏")
    public Result<Object> addGame(@RequestBody Game game) {
        gameMapper.insert(game);
        return Result.success("添加成功");
    }

    @PutMapping("/games/{id}")
    @ApiOperation("修改游戏")
    public Result<Object> updateGame(@PathVariable Long id, @RequestBody Game game) {
        game.setId(id);
        gameMapper.updateById(game);
        return Result.success("修改成功");
    }

    @DeleteMapping("/games/{id}")
    @ApiOperation("删除游戏")
    public Result<Object> deleteGame(@PathVariable Long id) {
        gameMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * CSV 批量导入游戏
     * CSV 格式：appid,name,genres,platforms,developers,publishers,release_date,price,rating,metacritic,cover_url
     */
    @PostMapping("/games/import")
    @ApiOperation("批量导入游戏（CSV）")
    public Result<Map<String, Object>> importGames(@RequestParam("file") MultipartFile file) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Game> games = new ArrayList<>();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));

            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; }
                if (line.trim().isEmpty()) continue;

                String[] fields = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (fields.length < 3) continue;

                Game game = new Game();
                game.setAppid(parseInt(fields[0].trim()));
                game.setName(clean(fields[1].trim()));
                if (fields.length > 2) game.setGenres(clean(fields[2].trim()));
                if (fields.length > 3) game.setPlatforms(clean(fields[3].trim()));
                if (fields.length > 4) game.setDevelopers(clean(fields[4].trim()));
                if (fields.length > 5) game.setPublishers(clean(fields[5].trim()));
                if (fields.length > 7) game.setPrice(parseDecimal(fields[7].trim()));
                if (fields.length > 9) game.setMetacritic(parseInt(fields[9].trim()));
                if (fields.length > 10) game.setCoverUrl(clean(fields[10].trim()));

                if (game.getAppid() > 0 && game.getName() != null && !game.getName().isEmpty()) {
                    games.add(game);
                }
            }
            reader.close();

            int imported = adminService.batchImportGames(games);
            result.put("total", games.size());
            result.put("imported", imported);
            result.put("skipped", games.size() - imported);
            return Result.success(result);

        } catch (Exception e) {
            result.put("error", e.getMessage());
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    // ============ 用户管理 ============

    @GetMapping("/users")
    @ApiOperation("用户管理列表")
    public Result<Page<User>> userList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam(required = false) String keyword) {

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(User::getUsername, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        return Result.success(userMapper.selectPage(page, wrapper));
    }

    @PutMapping("/users/{id}/status")
    @ApiOperation("禁用/启用用户")
    public Result<Object> toggleUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        userMapper.updateById(user);
        return Result.success(status == 1 ? "已启用" : "已禁用");
    }

    @PutMapping("/users/{id}/reset-password")
    @ApiOperation("重置用户密码")
    public Result<Object> resetPassword(@PathVariable Long id) {
        User user = new User();
        user.setId(id);
        user.setPassword(cn.hutool.crypto.digest.BCrypt.hashpw("123456"));
        userMapper.updateById(user);
        return Result.success("密码已重置为 123456");
    }

    // ============ 资讯管理 ============

    @GetMapping("/news")
    @ApiOperation("资讯管理列表")
    public Result<Page<News>> newsList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<News> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(News::getPublishTime);
        return Result.success(newsMapper.selectPage(page, wrapper));
    }

    @PostMapping("/news")
    @ApiOperation("新增资讯")
    public Result<Object> addNews(@RequestBody News news) {
        newsMapper.insert(news);
        return Result.success("添加成功");
    }

    @PutMapping("/news/{id}")
    @ApiOperation("修改资讯")
    public Result<Object> updateNews(@PathVariable Long id, @RequestBody News news) {
        news.setId(id);
        newsMapper.updateById(news);
        return Result.success("修改成功");
    }

    @DeleteMapping("/news/{id}")
    @ApiOperation("删除资讯")
    public Result<Object> deleteNews(@PathVariable Long id) {
        newsMapper.deleteById(id);
        return Result.success("删除成功");
    }

    @PostMapping("/news/fetch")
    @ApiOperation("从天聚数行拉取最新资讯")
    public Result<Map<String, Object>> fetchNews() {
        Map<String, Object> result = tianApiService.fetchAndSaveNews();
        if (result.containsKey("error")) {
            return Result.error(result.get("error").toString());
        }
        return Result.success("拉取完成", result);
    }

    // ============ 工具方法 ============

    private String clean(String s) {
        if (s == null) return null;
        return s.replaceAll("^\"|\"$", "").trim();
    }

    private Integer parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    private java.math.BigDecimal parseDecimal(String s) {
        try { return new java.math.BigDecimal(s); } catch (Exception e) { return null; }
    }
}
