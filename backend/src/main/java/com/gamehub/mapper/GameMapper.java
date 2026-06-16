package com.gamehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamehub.entity.Game;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 游戏 Mapper 接口
 */
@Mapper
public interface GameMapper extends BaseMapper<Game> {

    /**
     * 统计各类型游戏数量
     */
    @Select("SELECT genre, COUNT(*) as count FROM game, JSON_TABLE(genres, '$[*]' COLUMNS(genre VARCHAR(100) PATH '$')) AS jt GROUP BY genre ORDER BY count DESC")
    List<Map<String, Object>> countByGenre();

    /**
     * 统计各评分区间游戏数量
     */
    @Select("SELECT " +
            "  CASE " +
            "    WHEN metacritic >= 90 THEN '90-100' " +
            "    WHEN metacritic >= 80 THEN '80-89' " +
            "    WHEN metacritic >= 70 THEN '70-79' " +
            "    WHEN metacritic >= 60 THEN '60-69' " +
            "    ELSE '<60' " +
            "  END as score_range, " +
            "  COUNT(*) as count " +
            "FROM game WHERE metacritic IS NOT NULL " +
            "GROUP BY score_range ORDER BY score_range DESC")
    List<Map<String, Object>> countByScoreRange();

    /**
     * 统计各年度游戏发布数量
     */
    @Select("SELECT YEAR(release_date) as year, COUNT(*) as count FROM game WHERE release_date IS NOT NULL GROUP BY YEAR(release_date) ORDER BY year DESC")
    List<Map<String, Object>> countByYear();

    /**
     * 统计各平台游戏数量
     */
    @Select("SELECT platform, COUNT(*) as count FROM game, JSON_TABLE(platforms, '$[*]' COLUMNS(platform VARCHAR(100) PATH '$')) AS jt GROUP BY platform ORDER BY count DESC")
    List<Map<String, Object>> countByPlatform();

    /**
     * 统计价格区间游戏数量
     */
    @Select("SELECT " +
            "  CASE " +
            "    WHEN price = 0 OR price IS NULL THEN '免费' " +
            "    WHEN price <= 50 THEN '0-50元' " +
            "    WHEN price <= 100 THEN '50-100元' " +
            "    WHEN price <= 200 THEN '100-200元' " +
            "    ELSE '200元以上' " +
            "  END as price_range, " +
            "  COUNT(*) as count " +
            "FROM game " +
            "GROUP BY price_range")
    List<Map<String, Object>> countByPriceRange();
}
