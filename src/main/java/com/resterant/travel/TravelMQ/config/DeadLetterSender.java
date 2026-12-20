package com.resterant.travel.TravelMQ.config;

import com.resterant.travel.like.entity.LikeNotify;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 失败消息转投死信队列（兜底 + 可人工重放）
 */
@Component
public class DeadLetterSender {

    private static final Logger log = LoggerFactory.getLogger(DeadLetterSender.class);

    private final RabbitTemplate rabbitTemplate;

    public DeadLetterSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(Object payload) {
        try {
            rabbitTemplate.convertAndSend(
                    DeadLetterConfig.DLX_EXCHANGE,
                    DeadLetterConfig.DLX_ROUTING_KEY,
                    payload);
            log.warn("消息已转入死信队列: {}", payload);
        } catch (Exception e) {
            // 死信也发不出去，只能记日志（避免异常再抛出去把消费者拖死）
            log.error("死信投递失败: {}", e.getMessage());
        }
    }

    /** 延迟消息：先进 delay 队列，到期后自动走 DLX → 死信队列 */
    public void sendDelayed(Object payload) {
        try {
            rabbitTemplate.convertAndSend(DeadLetterConfig.DELAY_EXCHANGE, "delay.event", payload);
        } catch (Exception e) {
            log.error("延迟消息投递失败: {}", e.getMessage());
        }
    }

    /** 兼容：保留一个类型化重载，避免调用方强转 */
    public void sendLike(LikeNotify payload) {
        send(payload);
    }
}
