package com.gamehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamehub.entity.Game;
import com.gamehub.entity.News;
import com.gamehub.entity.User;
import com.gamehub.mapper.*;
import com.gamehub.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理服务实现
 */
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final GameMapper gameMapper;
    private final UserMapper userMapper;
    private final NewsMapper newsMapper;
    private final UserFavoriteMapper favoriteMapper;
    private final UserRatingMapper ratingMapper;
    private final BrowseHistoryMapper historyMapper;

    @Override
    @Transactional
    public int batchImportGames(List<Game> games) {
        int success = 0;
        int skipped = 0;
        for (Game game : games) {
            try {
                // 检查 appid 是否已存在
                Long count = gameMapper.selectCount(
                        new LambdaQueryWrapper<Game>().eq(Game::getAppid, game.getAppid()));
                if (count > 0) {
                    skipped++;
                    continue;
                }
                gameMapper.insert(game);
                success++;
            } catch (DuplicateKeyException e) {
                skipped++;
            }
        }
        return success;
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // 基础数据
        stats.put("totalGames", gameMapper.selectCount(null));
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalNews", newsMapper.selectCount(null));
        stats.put("totalFavorites", favoriteMapper.selectCount(null));
        stats.put("totalRatings", ratingMapper.selectCount(null));
        stats.put("totalBrowseHistory", historyMapper.selectCount(null));

        // 有 Metacritic 评分的游戏数
        stats.put("gamesWithMetacritic", gameMapper.selectCount(
                new LambdaQueryWrapper<Game>().isNotNull(Game::getMetacritic)));

        // 有封面图的游戏数
        stats.put("gamesWithCover", gameMapper.selectCount(
                new LambdaQueryWrapper<Game>().isNotNull(Game::getCoverUrl).ne(Game::getCoverUrl, "")));

        // 今日新增用户
        stats.put("todayNewUsers", userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreatedAt, java.time.LocalDate.now().atStartOfDay())));

        // 禁用用户数
        stats.put("disabledUsers", userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 0)));

        return stats;
    }
}
