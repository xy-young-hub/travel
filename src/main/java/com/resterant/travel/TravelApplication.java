package com.resterant.travel;

import com.resterant.travel.ai.controller.AiController;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

//依赖决定你能不能用某个外部包，然后外部包里面提供类，springboot通过自动配置在把这些类变成bean
//@Import({AiController.class})
@ComponentScan(basePackages ={"com.resterant"})//可以改成其他的包也行，但是写下这个注解后默认的范围就不生效了
@ServletComponentScan//开启了springboot对servlet组件的支持
@EnableScheduling//开启定时任务（点赞计数批量回写）
@SpringBootApplication//具备组件扫描功能，但是扫描的是启动类所在包及其子包，当前的启动类所在包就是com.resterant.travel
public class TravelApplication {

    public static void main(String[] args) {
        SpringApplication.run(TravelApplication.class, args);
    }

}
//方法一：组件扫描注解，需要外包里面的类有component注解
//方法二：@import注解，可以包外部类导入到ioc容器里面