package com.example.ajlogin.config;

import com.anji.captcha.service.CaptchaService;
import com.anji.captcha.service.impl.BlockPuzzleCaptchaServiceImpl;
import com.anji.captcha.service.impl.ClickWordCaptchaServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AjCaptchaConfig {

    private final AjCaptchaProperties prop;

    /**
     * 滑块验证码服务。不要加 @Primary，避免 Spring 固定注入某一个验证码服务。
     */
    @Bean("blockPuzzleCaptchaService")
    public CaptchaService blockPuzzleCaptchaService() {
        Properties config = baseConfig();
        config.setProperty("captcha.type", "blockPuzzle");

        CaptchaService service = new BlockPuzzleCaptchaServiceImpl();
        service.init(config);

        log.info("AJ-Captcha blockPuzzle service initialized, cacheType={}, aesStatus={}",
                prop.getCacheType(), prop.getAesStatus());
        return service;
    }

    /**
     * 文字点选验证码服务。与滑块服务独立初始化，Controller/AuthController 通过 CaptchaRouter 按类型选择。
     */
    @Bean("clickWordCaptchaService")
    public CaptchaService clickWordCaptchaService() {
        Properties config = baseConfig();
        config.setProperty("captcha.type", "clickWord");

        CaptchaService service = new ClickWordCaptchaServiceImpl();
        service.init(config);

        log.info("AJ-Captcha clickWord service initialized, cacheType={}, aesStatus={}",
                prop.getCacheType(), prop.getAesStatus());
        return service;
    }

    private Properties baseConfig() {
        Properties config = new Properties();

        // AJ-Captcha 1.4.0 AbstractCaptchaService 读取的是 captcha.* 这些 key。
        config.setProperty("captcha.cacheType", prop.getCacheType());
        config.setProperty("captcha.water.mark", prop.getWaterMark());
        config.setProperty("captcha.slip.offset", String.valueOf(prop.getSlipOffset()));
        config.setProperty("captcha.aes.status", String.valueOf(prop.getAesStatus()));
        config.setProperty("captcha.interference.options", String.valueOf(prop.getInterferenceOptions()));

        // blockPuzzle 初始化水印读取 captcha.water.font；clickWord 读取 captcha.font.type。
        config.setProperty("captcha.water.font", prop.getWaterFont());
        config.setProperty("captcha.font.type", prop.getFontType());

        return config;
    }
}
