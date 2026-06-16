package com.gamehub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 游戏资讯实体类
 */
@Data
@TableName("news")
public class News implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 资讯标题 */
    private String title;

    /** 来源 */
    private String source;

    /** 原文链接 */
    private String url;

    /** 配图URL */
    private String picUrl;

    /** 资讯内容 */
    private String content;

    /** 分类（行业新闻/新游上线/电竞赛事/攻略技巧） */
    private String category;

    /** 发布时间 */
    private LocalDateTime publishTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
