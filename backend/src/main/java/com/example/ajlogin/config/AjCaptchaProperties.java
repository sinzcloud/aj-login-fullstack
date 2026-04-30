package com.example.ajlogin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aj.captcha")
public class AjCaptchaProperties {
    private String cacheType = "redis";
    private String type = "blockPuzzle";
    private String waterMark = "AJ-Captcha";
    private String slipOffset = "10";
    private String aesStatus = "false";
    private String interferenceOptions = "0";
    private String waterFont = "C:/Windows/Fonts/simhei.ttf";
    private String fontType = "C:/Windows/Fonts/simhei.ttf";
}
