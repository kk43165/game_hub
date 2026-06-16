package com.gamehub.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 游戏详情 VO（前端展示用）
 */
@Data
public class GameVO {

    private Long id;
    private Integer appid;
    private String name;
    private String description;
    private List<String> genres;
    private List<String> platforms;
    private List<String> developers;
    private List<String> publishers;
    private LocalDate releaseDate;
    private BigDecimal price;
    private BigDecimal rating;
    private Integer metacritic;
    private String coverUrl;
    private List<String> screenshots;
    private List<String> tags;
    private Integer positiveRatings;
    private Integer negativeRatings;
    private Integer averagePlaytime;

    // 用户相关（登录状态下才有）
    private Boolean isFavorited;
    private Integer userScore;
}
