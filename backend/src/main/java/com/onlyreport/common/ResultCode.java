package com.onlyreport.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),

    // 认证相关 401xx
    UNAUTHORIZED(401, "未登录或登录已过期"),
    TOKEN_INVALID(40101, "Token无效"),
    TOKEN_EXPIRED(40102, "Token已过期"),

    // 权限相关 403xx
    FORBIDDEN(403, "无权限访问"),

    // 请求相关 400xx
    BAD_REQUEST(400, "请求参数错误"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),

    // 业务相关 5xxxx
    USER_NOT_FOUND(50001, "用户不存在"),
    USER_PASSWORD_ERROR(50002, "密码错误"),
    USER_EXISTS(50003, "用户已存在"),
    DATASOURCE_CONNECT_FAILED(50010, "数据源连接失败"),
    DATASOURCE_NOT_FOUND(50011, "数据源不存在"),
    REPORT_NOT_FOUND(50020, "报表不存在"),
    CHART_NOT_FOUND(50021, "图表不存在");

    private final Integer code;
    private final String message;
}
