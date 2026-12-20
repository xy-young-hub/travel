package com.resterant.travel.utils;

import cn.hutool.core.bean.BeanUtil;
import com.resterant.travel.user.Dto.UserDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Token 刷新拦截器
 * 每次请求自动刷新 Token 有效期
 */
public class RefreshTokenInterceptor implements HandlerInterceptor {
    //private static final Logger log = LoggerFactory.getLogger(RefreshTokenInterceptor.class);

    private StringRedisTemplate stringRedisTemplate;

    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 1. 获取请求头中的 token
        String token = request.getHeader("Authorization");

        // 2. 如果没有 token，直接放行（未登录用户不需要刷新）
        if (token == null || token.isEmpty()) {
            return true;
        }

        // 3. 从 Redis 中查询用户信息
        String key = RedisConstants.LOGIN_USER_KEY + token;
        Map<Object, Object> userMap = stringRedisTemplate.opsForHash().entries(key);

        // 4. 如果用户信息不存在，说明数据以及过期
        if (userMap.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }


        // 5. 刷新 token 有效期
        stringRedisTemplate.expire(key, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);

        return true;
    }

}
