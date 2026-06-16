package com.gamehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gamehub.dto.RatingRequest;
import com.gamehub.entity.UserRating;
import com.gamehub.mapper.UserRatingMapper;
import com.gamehub.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评分服务实现
 */
@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final UserRatingMapper ratingMapper;

    @Override
    public void rate(Long userId, Long gameId, RatingRequest request) {
        // 查询是否已评分
        UserRating existing = ratingMapper.selectOne(new LambdaQueryWrapper<UserRating>()
                .eq(UserRating::getUserId, userId)
                .eq(UserRating::getGameId, gameId));

        if (existing != null) {
            // 更新
            existing.setScore(request.getScore());
            existing.setComment(request.getComment());
            ratingMapper.updateById(existing);
        } else {
            // 新增
            UserRating rating = new UserRating();
            rating.setUserId(userId);
            rating.setGameId(gameId);
            rating.setScore(request.getScore());
            rating.setComment(request.getComment());
            ratingMapper.insert(rating);
        }
    }

    @Override
    public UserRating getUserRating(Long userId, Long gameId) {
        return ratingMapper.selectOne(new LambdaQueryWrapper<UserRating>()
                .eq(UserRating::getUserId, userId)
                .eq(UserRating::getGameId, gameId));
    }

    @Override
    public List<UserRating> getUserRatings(Long userId) {
        return ratingMapper.selectList(new LambdaQueryWrapper<UserRating>()
                .eq(UserRating::getUserId, userId)
                .orderByDesc(UserRating::getUpdatedAt));
    }
}
