package com.gamehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamehub.common.exception.BusinessException;
import com.gamehub.entity.Game;
import com.gamehub.entity.UserFavorite;
import com.gamehub.mapper.GameMapper;
import com.gamehub.mapper.UserFavoriteMapper;
import com.gamehub.service.FavoriteService;
import com.gamehub.vo.GameVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 收藏服务实现
 */
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserFavoriteMapper favoriteMapper;
    private final GameMapper gameMapper;

    @Override
    public void addFavorite(Long userId, Long gameId) {
        // 检查是否已收藏
        if (isFavorited(userId, gameId)) {
            throw new BusinessException("已收藏该游戏");
        }
        // 检查游戏是否存在
        if (gameMapper.selectById(gameId) == null) {
            throw new BusinessException("游戏不存在");
        }
        UserFavorite fav = new UserFavorite();
        fav.setUserId(userId);
        fav.setGameId(gameId);
        favoriteMapper.insert(fav);
    }

    @Override
    public void removeFavorite(Long userId, Long gameId) {
        favoriteMapper.delete(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getGameId, gameId));
    }

    @Override
    public boolean isFavorited(Long userId, Long gameId) {
        return favoriteMapper.selectCount(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getGameId, gameId)) > 0;
    }

    @Override
    public List<GameVO> getUserFavorites(Long userId, int pageNum, int pageSize) {
        // 查询收藏记录
        Page<UserFavorite> page = new Page<>(pageNum, pageSize);
        favoriteMapper.selectPage(page, new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreatedAt));

        // 转换为 GameVO
        return page.getRecords().stream().map(fav -> {
            Game game = gameMapper.selectById(fav.getGameId());
            if (game == null) return null;
            return toGameVO(game);
        }).filter(vo -> vo != null).collect(Collectors.toList());
    }

    @Override
    public List<Long> getUserFavoriteGameIds(Long userId) {
        List<UserFavorite> favs = favoriteMapper.selectList(
                new LambdaQueryWrapper<UserFavorite>().eq(UserFavorite::getUserId, userId));
        return favs.stream().map(UserFavorite::getGameId).collect(Collectors.toList());
    }

    private GameVO toGameVO(Game game) {
        GameVO vo = new GameVO();
        vo.setId(game.getId());
        vo.setAppid(game.getAppid());
        vo.setName(game.getName());
        vo.setCoverUrl(game.getCoverUrl());
        vo.setMetacritic(game.getMetacritic());
        vo.setRating(game.getRating());
        vo.setPrice(game.getPrice());
        vo.setReleaseDate(game.getReleaseDate());
        return vo;
    }
}
