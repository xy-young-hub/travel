package com.resterant.travel.TravelMQ.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 死信队列的消费者。
 * 这里只打印日志（真实项目可以接人工重放、告警、落库等）。
 */
@Component
public class DlqListener {

    private static final Logger log = LoggerFactory.getLogger(DlqListener.class);

    @RabbitListener(queues = DeadLetterConfig.DLX_QUEUE)
    public void onDeadLetter(Message message) {
        log.warn("收到死信消息: {}", new String(message.getBody()));
    }
}
