package com.gamehub.common.result;

import lombok.Getter;

/**
 * 返回状态码枚举
 *
 * @author GameHub
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有操作权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    // 用户相关 10xx
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户名已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_DISABLED(1004, "账号已被禁用"),

    // 游戏相关 20xx
    GAME_NOT_FOUND(2001, "游戏不存在"),
    GAME_ALREADY_EXISTS(2002, "游戏已存在"),

    // 资讯相关 30xx
    NEWS_NOT_FOUND(3001, "资讯不存在"),

    // 系统相关 90xx
    SYSTEM_ERROR(9001, "系统异常，请联系管理员"),
    API_RATE_LIMIT(9002, "API 调用频率超限"),
    EXTERNAL_API_ERROR(9003, "外部 API 调用失败");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
