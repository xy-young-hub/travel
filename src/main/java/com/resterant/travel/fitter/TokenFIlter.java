package com.resterant.travel.fitter;

import com.resterant.travel.utils.JwtUtils;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
//@WebFilter(urlPatterns = "/*")
public class TokenFIlter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(TokenFIlter.class);

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        //1获取请求路径
String requestURI = request.getRequestURI();



      //2判断是不是登录请求，如果路径包含/login就是登录操作，就需要放�?
if (requestURI.startsWith("/login")) {
    log.info("欢迎登录");
    filterChain.doFilter(servletRequest, servletResponse);
    return;
}

      //3获取请求头token
String token = request.getHeader("Authorization");

      //4判断令牌是不是存在，如果不存在则返回401
    if (token == null|| token.isEmpty()) {
        log.info("令牌是空的，401，先登录");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return;
    }

      //5token存在就去校验
       try {
           JwtUtils.parseToken(token);
       }catch (Exception e){
           log.info("令牌非法");
           response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
          return;
       }


      //6校验通过才放�?
        log.info("放行");
       filterChain.doFilter(servletRequest, servletResponse);
       log.info("放行");
    }
}
