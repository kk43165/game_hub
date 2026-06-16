package com.gamehub.service;

import com.gamehub.entity.Game;

/**
 * 后台管理服务接口
 */
public interface AdminService {

    /**
     * 批量导入游戏（从 CSV 数据）
     */
    int batchImportGames(java.util.List<Game> games);

    /**
     * 获取后台数据概览
     */
    java.util.Map<String, Object> getDashboardStats();
}
