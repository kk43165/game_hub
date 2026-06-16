package com.gamehub.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * AI 推荐请求 DTO
 */
@Data
public class RecommendRequest {

    @NotBlank(message = "偏好描述不能为空")
    private String preference;
}
