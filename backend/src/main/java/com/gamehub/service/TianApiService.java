package com.gamehub.service;

import java.util.Map;

/**
 * 天聚数行资讯服务
 */
public interface TianApiService {

    /**
     * 从外部 API 拉取最新资讯并保存到数据库
     */
    Map<String, Object> fetchAndSaveNews();
}
