package com.resterant.travel.aop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

//@Aspect
@Component
public class Myaspect5
{
    private static final Logger log = LoggerFactory.getLogger(Myaspect5.class);

 @Before("Myaspect1.pt()")
 public void before()
 {
log.info("before");
 }
    //execution(访问修饰符 返回值 包名.类名.方法名（方法参数）throws 异常) 问号表示前面的可以省略，也就是
    //  访问修饰符 包名.类名,throws 异常，已经把类名换成接口，这样即使实现类的方法变了切入点表达式依然成立
    //*匹配任意一个，可以出现在返回值，包名，类名，方法名，方法形参以及方法名的一部分，比如get*表示以et开头的方法
    //..匹配任意多个，任意级的包或任意类任意个数的参数
@After("execution(public void com.resterant.travel.ai.service.AiService.addAi(com.resterant.travel.ai.Dto.AiDto))")
public  void after()
{
log.info("after");
}
    @After("execution(public * com.resterant.travel.ai.service.AiService.addAi(com.resterant.travel.ai.Dto.AiDto))")
    public  void after1()
    {
        log.info("after");
    }
    @After("execution(public * com.*.travel.ai.service.AiService.addAi(com.resterant.travel.ai.Dto.AiDto))")
    public  void after2()
    {
        log.info("after");
    }
    @After("execution(public * com..addAi(com.resterant.travel.ai.Dto.AiDto))")
    public  void after3()
    {
        log.info("after");
    }

@After("@annotation(com.resterant.travel.anno.LogOperation)")
    public void after4()
{
    log.info("after");
}
}

