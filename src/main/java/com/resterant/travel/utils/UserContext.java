package com.resterant.travel.utils;

import com.resterant.travel.user.Dto.UserDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 用户上下文工具类
 * 从当前请求中获取用户信息（通过 JWT 解析后存入 request 属性）
 */
public class UserContext {
    
    /**
     * 从当前请求中获取用户信息
     * 
     * @return UserDto 用户信息，如果未登录则返回 null
     */
    public static UserDto getCurrentUser() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        
        HttpServletRequest request = attributes.getRequest();
        return (UserDto) request.getAttribute(TokenInterceptor.USER_ATTRIBUTE);
    }
    
    /**
     * 从当前请求中获取用户 ID
     * 
     * @return 用户 ID，如果未登录则返回 null
     */
    public static Long getCurrentUserId() {
        UserDto user = getCurrentUser();
        return user != null ? user.getUserId() : null;
    }
    
    /**
     * 从当前请求中获取用户名
     * 
     * @return 用户名，如果未登录则返回 null
     */
    public static String getCurrentUsername() {
        UserDto user = getCurrentUser();
        return user != null ? user.getUsername() : null;
    }
}
//UserContext 并不存储任何东西，它只是一个“读取器”。数据还在 request 上，它只是帮你找到那个 request。
//完整链路，用户登录后生成jwt令牌，然后没有前端你需要自己手动在apipost的Authorization里面放入这个令牌，然后拦截器会拦截除了
//登录注册之外的全部请求，就会从这些请求的request的Authorization属性里面获取token，然后解析token，将token中的用户信息存入request属性中，然后放行。
//然后如果这个请求需要用到用户信息，就可以通过usercontext来获取request里面的用户信息
