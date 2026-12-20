package com.resterant.travel.aop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
//@Aspect
public class Myaspect7 {
    private static final Logger log = LoggerFactory.getLogger(Myaspect7.class);

    @Before("execution(* com.resterant.travel.ai.controller.*.*(..))")
        public void before(JoinPoint joinPoint){
        log.info("before method");
        //获取目标对象
       Object target= joinPoint.getTarget();
        log.info(target.toString());
        //获取目标类
      String classname=joinPoint.getArgs().getClass().getName();
        log.info("目标类名: {}",classname);
        //获取目标方法
     String methodName=joinPoint.getSignature().getName();
     log.info("目标方法名: {}",methodName);
        //获取目标方法的参数
        Object[] args=joinPoint.getArgs();
        log.info("目标方法运行的请求参数: {}", Arrays.toString(args));
        }
}
