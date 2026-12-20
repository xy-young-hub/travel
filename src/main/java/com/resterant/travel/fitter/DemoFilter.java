package com.resterant.travel.fitter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
//@WebFilter(urlPatterns = "/*")
public class DemoFilter implements Filter {
    private static final Logger log = LoggerFactory.getLogger(DemoFilter.class);

    @Override//只在服务器启动时运行一�?
    public void init(FilterConfig filterConfig) throws ServletException {
log.info("init111111111111111111111111111111111111");
    }
    @Override//拦截到请求方法后执行
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException
    {
        log.info("拦截到请求");
//放行
        filterChain.doFilter(servletRequest, servletResponse);
    }
    @Override
    public void destroy() {
log.info("destroy111111111111111111111111111111111111");
    }
}
