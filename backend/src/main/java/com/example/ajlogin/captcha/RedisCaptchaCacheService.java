package com.example.ajlogin.captcha;

import com.anji.captcha.service.CaptchaCacheService;
import com.example.ajlogin.config.SpringContextHolder;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

public class RedisCaptchaCacheService implements CaptchaCacheService {

    private StringRedisTemplate redisTemplate() {
        return SpringContextHolder.getBean(StringRedisTemplate.class);
    }

    @Override
    public void set(String key, String value, long expiresInSeconds) {
        redisTemplate().opsForValue().set(key, value, expiresInSeconds, TimeUnit.SECONDS);
    }

    @Override
    public boolean exists(String key) {
        return Boolean.TRUE.equals(redisTemplate().hasKey(key));
    }

    @Override
    public void delete(String key) {
        redisTemplate().delete(key);
    }

    @Override
    public String get(String key) {
        return redisTemplate().opsForValue().get(key);
    }

    @Override
    public Long increment(String key, long val) {
        return redisTemplate().opsForValue().increment(key, val);
    }

    @Override
    public String type() {
        return "redis";
    }
}
