package com.gamehub.service;

import com.gamehub.dto.RatingRequest;
import com.gamehub.entity.UserRating;

import java.util.List;

/**
 * 评分服务接口
 */
public interface RatingService {

    /**
     * 评分/修改评分
     */
    void rate(Long userId, Long gameId, RatingRequest request);

    /**
     * 获取用户对游戏的评分
     */
    UserRating getUserRating(Long userId, Long gameId);

    /**
     * 获取用户评分列表
     */
    List<UserRating> getUserRatings(Long userId);
}
