package com.resterant.travel.MQstudy.publisher;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;

@SpringBootTest//一、什么时候需要 @SpringBootTest只有当你要用 @Autowired 注入 Spring 管理的 Bean 时，才需要：
public class PublisherDemo {
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Test
    public void sendMessage() {
        String queueName = "travel_agent1";
        String message="Hello,travel_agent20000000000000000";
        rabbitTemplate.convertAndSend(queueName,message);
    }
    @Test
    public void sendMessageFanout() {
        String exchangeName = "amq.fanout";
        String message="Hello,travel_agent1and2and3and4and5,bbbbbbb";
        rabbitTemplate.convertAndSend(exchangeName,null,message);
    }
}
