package com.resterant.travel.utils;

import com.resterant.travel.user.Dto.UserDto;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TokenInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(TokenInterceptor.class);

    
    public static final String USER_ATTRIBUTE = "currentUser";
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //用jwt来校验用户是否登录，用户信息通过JWT令牌获取
        //1获取请求路径
        String requestURI = request.getRequestURI();

        //2判断是不是登录请求，如果路径包含/login就是登录操作，就需要放行
        if (requestURI.startsWith("/login") || requestURI.startsWith("/user/register")) {
            log.info("欢迎登录/注册");
            return true;
        }

        //3获取请求头token
        String token = request.getHeader("Authorization");

        //4判断令牌是不是存在，如果不存在则返回401
        if (token == null || token.isEmpty()) {
            log.info("令牌是空的，401，先登录");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        //5token存在就去校验，解析用户信息
        try {
            Claims claims = JwtUtils.parseToken(token);
            
            // 从JWT中提取用户信息
            Long userId = claims.get("userId", Long.class);
            String username = claims.get("userName", String.class);
            
            // 构建 UserDto 对象
            UserDto userDto = new UserDto();
            userDto.setUserId(userId);
            userDto.setUsername(username);
            
            // 将用户信息存储在request属性中，供后续使用
            request.setAttribute(USER_ATTRIBUTE, userDto);

            log.info("令牌合法: {}", username);
            return true;
        } catch (Exception e) {
            log.info("令牌非法: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
    }
}
