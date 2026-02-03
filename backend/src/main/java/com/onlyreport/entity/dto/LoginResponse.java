package com.onlyreport.entity.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录响应DTO
 */
@Data
@Builder
public class LoginResponse {

    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String role;
    private String token;
}
