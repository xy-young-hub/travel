package com.resterant.travel.aop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Component
//@Aspect
public class Myaspect1 {
    private static final Logger log = LoggerFactory.getLogger(Myaspect1.class);

    @Pointcut("execution(* com.resterant.travel.ai.controller.AiController.*(..))")
    public void pt()
    {
//execution(访问修饰符 返回值 包名.类名.方法名（方法参数）throws 异常) 问号表示前面的可以省略，也就是
      //  访问修饰符 包名.类名,throws 异常
    }
    //前置通知，在目标方法运行之前运行
    @Before("pt()")
    public void before(){
        log.info("前置通知");
    }
    //环绕通知，在目标方法运行前后都执行
    @Around("execution(* com.resterant.travel.ai.controller.AiController.*(..))")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable{
        log.info("环绕通知");
        log.info("before");
        Object proceed = joinPoint.proceed();
        log.info("after");
        return proceed;
    }
//后置通知,在目标方法运行之后运行，无论是否出现异常都会执行
    @After("execution(* com.resterant.travel.ai.controller.AiController.*(..))")
    public void after() throws Throwable{

        log.info("后置通知");

    }
    //返回后通知，目标方法运行后运行，有异常不运行
    @AfterReturning("execution(* com.resterant.travel.ai.controller.AiController.*(..))")
    public void afterReturning() throws Throwable{

        log.info("返回后通知");

    }
    //异常后通知，目标方法运行后运行，异常抛出后运行
    @AfterThrowing("execution(* com.resterant.travel.ai.controller.AiController.*(..))")
    public void afterThrowing() throws Throwable{

        log.info("异常后通知");

    }


}
