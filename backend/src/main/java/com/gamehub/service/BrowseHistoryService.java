package com.gamehub.service;

import com.gamehub.vo.GameVO;

import java.util.List;

/**
 * 浏览历史服务接口
 */
public interface BrowseHistoryService {

    /**
     * 记录浏览
     */
    void record(Long userId, Long gameId);

    /**
     * 获取最近浏览记录
     */
    List<GameVO> getRecentHistory(Long userId, int limit);
}
