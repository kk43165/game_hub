package com.gamehub.service;

import com.gamehub.entity.Game;
import com.gamehub.vo.GameVO;

import java.util.List;

/**
 * 收藏服务接口
 */
public interface FavoriteService {

    /**
     * 收藏游戏
     */
    void addFavorite(Long userId, Long gameId);

    /**
     * 取消收藏
     */
    void removeFavorite(Long userId, Long gameId);

    /**
     * 检查是否已收藏
     */
    boolean isFavorited(Long userId, Long gameId);

    /**
     * 获取用户收藏列表
     */
    List<GameVO> getUserFavorites(Long userId, int pageNum, int pageSize);

    /**
     * 获取用户收藏的游戏ID列表
     */
    List<Long> getUserFavoriteGameIds(Long userId);
}
