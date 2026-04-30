package com.example.ajlogin.captcha;

import com.anji.captcha.service.CaptchaService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CaptchaRouter {

    private final CaptchaService blockPuzzleCaptchaService;
    private final CaptchaService clickWordCaptchaService;

    public CaptchaRouter(
            @Qualifier("blockPuzzleCaptchaService") CaptchaService blockPuzzleCaptchaService,
            @Qualifier("clickWordCaptchaService") CaptchaService clickWordCaptchaService
    ) {
        this.blockPuzzleCaptchaService = blockPuzzleCaptchaService;
        this.clickWordCaptchaService = clickWordCaptchaService;
    }

    public CaptchaService get(String captchaType) {
        if (StringUtils.hasText(captchaType) && "clickWord".equalsIgnoreCase(captchaType)) {
            return clickWordCaptchaService;
        }
        return blockPuzzleCaptchaService;
    }

    public String normalizeType(String captchaType) {
        return "clickWord".equalsIgnoreCase(captchaType) ? "clickWord" : "blockPuzzle";
    }
}
