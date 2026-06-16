package com.gamehub.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 缓存服务
 * 封装 Redis 常用操作，提供统一的缓存 Key 管理
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    // ============ 缓存 Key 前缀 ============
    public static final String GAME_DETAIL = "game:detail:";
    public static final String GAME_LIST = "game:list:";
    public static final String ANALYTICS_PREFIX = "analytics:";
    public static final String TOP_GAMES = "game:top";
    public static final String DASHBOARD_STATS = "admin:dashboard";
    public static final String USER_FAVORITE_IDS = "user:fav:ids:";

    // ============ 通用操作 ============

    /**
     * 设置缓存
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.warn("Redis set 失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 获取缓存
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && clazz.isInstance(value)) {
                return (T) value;
            }
        } catch (Exception e) {
            log.warn("Redis get 失败: key={}, error={}", key, e.getMessage());
        }
        return null;
    }

    /**
     * 获取缓存（Object 类型）
     */
    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis get 失败: key={}, error={}", key, e.getMessage());
        }
        return null;
    }

    /**
     * 删除缓存
     */
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis delete 失败: key={}, error={}", key, e.getMessage());
        }
    }

    /**
     * 按前缀删除缓存
     */
    public void deleteByPrefix(String prefix) {
        try {
            java.util.Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("Redis deleteByPrefix 失败: prefix={}, error={}", prefix, e.getMessage());
        }
    }

    /**
     * 判断缓存是否存在
     */
    public boolean exists(String key) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        } catch (Exception e) {
            return false;
        }
    }

    // ============ 便捷方法 ============

    /**
     * 缓存游戏详情（30 分钟）
     */
    public void cacheGameDetail(Long gameId, Object game) {
        set(GAME_DETAIL + gameId, game, 30, TimeUnit.MINUTES);
    }

    public Object getCachedGameDetail(Long gameId) {
        return get(GAME_DETAIL + gameId);
    }

    /**
     * 缓存 Top 游戏（1 小时）
     */
    public void cacheTopGames(Object games) {
        set(TOP_GAMES, games, 1, TimeUnit.HOURS);
    }

    public Object getCachedTopGames() {
        return get(TOP_GAMES);
    }

    /**
     * 缓存数据分析结果（2 小时）
     */
    public void cacheAnalytics(String type, Object data) {
        set(ANALYTICS_PREFIX + type, data, 2, TimeUnit.HOURS);
    }

    public Object getCachedAnalytics(String type) {
        return get(ANALYTICS_PREFIX + type);
    }

    /**
     * 缓存 Dashboard 统计（10 分钟）
     */
    public void cacheDashboardStats(Object stats) {
        set(DASHBOARD_STATS, stats, 10, TimeUnit.MINUTES);
    }

    public Object getCachedDashboardStats() {
        return get(DASHBOARD_STATS);
    }

    /**
     * 清除游戏相关缓存（游戏数据变更时调用）
     */
    public void evictGameCache() {
        deleteByPrefix(GAME_DETAIL);
        deleteByPrefix(GAME_LIST);
        delete(TOP_GAMES);
        deleteByPrefix(ANALYTICS_PREFIX);
        delete(DASHBOARD_STATS);
    }
}
