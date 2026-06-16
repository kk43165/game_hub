package com.gamehub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 游戏实体类
 *
 * @author GameHub
 */
@Data
@TableName("game")
public class Game implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Steam AppID
     */
    private Integer appid;

    /**
     * 游戏名称
     */
    private String name;

    /**
     * 游戏简介
     */
    private String description;

    /**
     * 类型列表（JSON格式）
     */
    private String genres;

    /**
     * 平台列表（JSON格式）
     */
    private String platforms;

    /**
     * 开发商列表（JSON格式）
     */
    private String developers;

    /**
     * 发行商列表（JSON格式）
     */
    private String publishers;

    /**
     * 发售日期
     */
    private LocalDate releaseDate;

    /**
     * 价格（元）
     */
    private BigDecimal price;

    /**
     * RAWG 评分（0-5）
     */
    private BigDecimal rating;

    /**
     * Metacritic 评分（0-100）
     */
    private Integer metacritic;

    /**
     * 封面图 URL
     */
    private String coverUrl;

    /**
     * 截图URL列表（JSON格式）
     */
    private String screenshots;

    /**
     * 标签列表（JSON格式）
     */
    private String tags;

    /**
     * Steam 好评数
     */
    private Integer positiveRatings;

    /**
     * Steam 差评数
     */
    private Integer negativeRatings;

    /**
     * 平均游玩时长（分钟）
     */
    private Integer averagePlaytime;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
