package com.example.ajlogin.controller;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.example.ajlogin.captcha.CaptchaRouter;
import com.anji.captcha.util.AESUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/captcha")
@RequiredArgsConstructor
public class CaptchaController {

    private final CaptchaRouter captchaRouter;

    @PostMapping("/get")
    public ResponseModel get(@RequestBody(required = false) CaptchaVO captchaVO) {
        if (captchaVO == null) {
            captchaVO = new CaptchaVO();
        }
        String type = captchaRouter.normalizeType(captchaVO.getCaptchaType());
        captchaVO.setCaptchaType(type);

        log.info("AJ-Captcha get: type={}, service={}", type, captchaRouter.get(type).getClass().getSimpleName());
        return captchaRouter.get(type).get(captchaVO);
    }

    @PostMapping("/check")
    public ResponseModel check(@RequestBody CaptchaVO captchaVO) {
        String type = captchaRouter.normalizeType(captchaVO.getCaptchaType());
        captchaVO.setCaptchaType(type);

        log.info("AJ-Captcha check: type={}, token={}, pointJson={}, service={}",
                type, captchaVO.getToken(), captchaVO.getPointJson(), captchaRouter.get(type).getClass().getSimpleName());
        return captchaRouter.get(type).check(captchaVO);
    }
}
