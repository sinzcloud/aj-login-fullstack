package com.example.ajlogin.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    private String captchaVerification;
    private String captchaType;
    private String token;
    private String pointJson;
    private String rawPointJson;
    private String secretKey;
}
