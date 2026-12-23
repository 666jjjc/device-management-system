package com.dms.device.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Token 黑名单 / 在线状态（Redis 不可用时自动降级，不影响登录）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String BLACKLIST_KEY = "dms:token:blacklist:";
    private static final String ONLINE_KEY = "dms:token:online:";

    private final StringRedisTemplate redisTemplate;

    public void online(String token, Long userId, long expireSeconds) {
        try {
            redisTemplate.opsForValue().set(ONLINE_KEY + token, String.valueOf(userId), expireSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis 不可用，跳过在线状态写入: {}", e.getMessage());
        }
    }

    public void logout(String token, long expireSeconds) {
        try {
            redisTemplate.opsForValue().set(BLACKLIST_KEY + token, "1", Math.max(expireSeconds, 60), TimeUnit.SECONDS);
            redisTemplate.delete(ONLINE_KEY + token);
        } catch (Exception e) {
            log.warn("Redis 不可用，注销仅清理本地登录态: {}", e.getMessage());
        }
    }

    public boolean isBlacklisted(String token) {
        try {
            Boolean exists = redisTemplate.hasKey(BLACKLIST_KEY + token);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            return false;
        }
    }
}
