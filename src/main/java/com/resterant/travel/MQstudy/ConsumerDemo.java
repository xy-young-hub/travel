package com.resterant.travel.MQstudy;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * MQ 学习用消费者
 *
 * 用 org.springframework.amqp.core.Message 接收原始消息，
 * 绕开 Jackson 把 JSON 反序列化成 String 时可能出现的转换问题，
 * 任何消息都能打印出来，便于排查。
 */
@Component
public class ConsumerDemo {

    @RabbitListener(queues = "travel_agent1")
    public void receiveMessage1(Message message) {
        System.out.println("=== 111 收到消息 ===");
        System.out.println("  body       : " + new String(message.getBody()));
        System.out.println("  contentType: " + message.getMessageProperties().getContentType());
        System.out.println("  headers    : " + message.getMessageProperties().getHeaders());
    }

    @RabbitListener(queues = "travel_agent2")
    public void receiveMessage2(Message message) {
        System.out.println("=== 222 收到消息 ===");
        System.out.println("  body       : " + new String(message.getBody()));
        System.out.println("  contentType: " + message.getMessageProperties().getContentType());
        System.out.println("  headers    : " + message.getMessageProperties().getHeaders());
    }
}
/*
* SpringAMQP如何收发消息？

① 引入spring-boot-starter-amqp依赖

② 配置rabbitmq服务端信息

③ 利用RabbitTemplate发送消息

④ 利用@RabbitListener注解声明要监听的队列，监听消息*/