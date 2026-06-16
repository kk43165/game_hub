package com.gamehub.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录成功返回 VO
 */
@Data
public class LoginVO {

    private Long userId;
    private String username;
    private String email;
    private String avatar;
    private String role;
    private String token;
    private LocalDateTime createdAt;
}
