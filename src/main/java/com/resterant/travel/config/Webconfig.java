package com.resterant.travel.config;

import com.resterant.travel.utils.TokenInterceptor;
import com.resterant.travel.utils.RefreshTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 配置类
 * 配置拦截器
 */
@Configuration
public class Webconfig implements WebMvcConfigurer {

    /** 放行的静态资源：前端页面本身不能被登录拦截，否则页面都打不开 */
    private static final String[] STATIC_WHITELIST = {
            "/",
            "/index.html",
            "/favicon.ico",
            "/css/**",
            "/js/**",
            "/img/**",
            "/images/**",
            "/assets/**",
            "/webjars/**",
            "/error"
    };

    @Autowired
    private TokenInterceptor tokenInterceptor;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. Token 刷新拦截器（最先执行，刷新 Token 有效期）,只要用户有操作，redis就不会挂机
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/user/register")
                .excludePathPatterns(STATIC_WHITELIST)
                .order(0);

        // 2. Token 认证拦截器（后执行，验证 Token 合法性）
        registry.addInterceptor(tokenInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/user/register")
                .excludePathPatterns(STATIC_WHITELIST)
                .order(1);
    }
}
