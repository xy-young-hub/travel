package com.resterant.travel.aop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class MyAspect {
    private static final Logger log = LoggerFactory.getLogger(MyAspect.class);

    @Around("execution(* com.resterant.travel.*.controller.*.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable
    {

Object proceed = joinPoint.proceed();
return proceed;

    }

}
