package com.gamehub.vo;

import lombok.Data;

import java.util.List;

/**
 * AI 推荐结果 VO
 */
@Data
public class RecommendVO {

    /** 推荐的游戏列表 */
    private List<RecommendItem> games;

    /** AI 总结 */
    private String summary;

    @Data
    public static class RecommendItem {
        private Long gameId;
        private String name;
        private String coverUrl;
        private Integer metacritic;
        private String genres;
        private String reason;  // 推荐理由
    }
}
