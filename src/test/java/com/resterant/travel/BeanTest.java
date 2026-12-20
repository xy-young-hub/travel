package com.resterant.travel;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
@SpringBootTest
public class BeanTest
{
    @Autowired
    private ApplicationContext applicationContext;//这个就是ioc容器
    @Test
    void Getbean1()
    {
for(int i=0;i<5;i++)
    System.out.println(applicationContext.getBean("aiService"));//每次都是一样的，启动时就建立了这个bean并且放在ioc容器里面了

    }

}
