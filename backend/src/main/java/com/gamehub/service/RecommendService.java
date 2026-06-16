package com.gamehub.service;

import com.gamehub.vo.GameVO;
import com.gamehub.vo.RecommendVO;

import java.util.List;

/**
 * 推荐服务接口
 */
public interface RecommendService {

    /**
     * 协同过滤推荐（基于用户行为）
     */
    List<GameVO> collaborativeFilterRecommend(Long userId, int limit);

    /**
     * AI 对话式推荐（基于自然语言偏好描述）
     */
    RecommendVO aiRecommend(Long userId, String preference);

    /**
     * 随机推荐一款高分游戏
     */
    GameVO randomRecommend();
}
