package com.example.ajlogin.controller;

import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.util.AESUtil;
import com.example.ajlogin.captcha.CaptchaRouter;
import com.example.ajlogin.dto.ApiResult;
import com.example.ajlogin.dto.LoginRequest;
import com.example.ajlogin.entity.SysUser;
import com.example.ajlogin.repository.SysUserRepository;
import com.example.ajlogin.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CaptchaRouter captchaRouter;
    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ApiResult<Map<String, Object>> login(@RequestBody LoginRequest request) {
        String type = captchaRouter.normalizeType(request.getCaptchaType());
        String rawPointJson = StringUtils.hasText(request.getRawPointJson())
                ? request.getRawPointJson()
                : request.getPointJson();

        String captchaVerification = request.getCaptchaVerification();
        if (!StringUtils.hasText(captchaVerification)
                && StringUtils.hasText(request.getToken())
                && StringUtils.hasText(rawPointJson)
                && StringUtils.hasText(request.getSecretKey())) {
            try {
                captchaVerification = AESUtil.aesEncrypt(
                        request.getToken() + "---" + rawPointJson,
                        request.getSecretKey()
                );
            } catch (Exception e) {
                return ApiResult.fail(400, "验证码参数生成失败");
            }
        }

        if (!StringUtils.hasText(captchaVerification)) {
            return ApiResult.fail(400, "验证码参数不能为空");
        }

        CaptchaVO captchaVO = new CaptchaVO();
        captchaVO.setCaptchaType(type);
        captchaVO.setToken(request.getToken());
        captchaVO.setPointJson(rawPointJson);
        captchaVO.setCaptchaVerification(captchaVerification);

        ResponseModel captchaResult = captchaRouter.get(type).verification(captchaVO);
        if (!captchaResult.isSuccess()) {
            return ApiResult.fail(400, "验证码校验失败");
        }

        SysUser user = userRepository.findByUsername(request.getUsername()).orElse(null);
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ApiResult.fail(401, "账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            return ApiResult.fail(403, "账号已禁用");
        }

        String token = jwtUtil.generateToken(user.getUsername());
        return ApiResult.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "nickname", user.getNickname()
        ));
    }

    @GetMapping("/me")
    public ApiResult<Map<String, Object>> me() {
        return ApiResult.ok(Map.of("message", "JWT 已认证，可以访问受保护接口"));
    }
}
