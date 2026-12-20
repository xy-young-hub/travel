package com.resterant.travel.TravelMQ.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 死信队列 + 延迟队列
 *
 * 为什么要单独建一套？因为原来的 queue.event.* 队列已经在 RabbitMQ 上存在，
 * 直接给它们加参数（x-dead-letter-exchange）会报 PRECONDITION_FAILED，
 * 所以这里新增一组交换机/队列，消费失败时主动把消息转投过来。
 *
 * 拓扑：
 *   消费者处理失败 → 手动发到 travel.dlx → queue.event.dlq（死信队列，人工处理）
 *   延迟消息     → travel.delay → queue.event.delay（等 30 秒）→ travel.dlx → queue.event.dlq
 */
@Configuration
public class DeadLetterConfig {

    /** 死信交换机 */
    public static final String DLX_EXCHANGE = "travel.dlx";

    /** 死信队列 */
    public static final String DLX_QUEUE = "queue.event.dlq";

    /** 死信路由键 */
    public static final String DLX_ROUTING_KEY = "dlx.event";

    /** 延迟交换机 */
    public static final String DELAY_EXCHANGE = "travel.delay";

    /** 延迟队列 */
    public static final String DELAY_QUEUE = "queue.event.delay";

    /** 延迟时间：30 秒 */
    private static final int DELAY_MILLISECONDS = 30_000;

    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue dlxQueue() {
        return QueueBuilder.durable(DLX_QUEUE).build();
    }

    @Bean
    public Binding dlxBinding() {
        return BindingBuilder.bind(dlxQueue()).to(dlxExchange()).with(DLX_ROUTING_KEY);
    }

    @Bean
    public DirectExchange delayExchange() {
        return new DirectExchange(DELAY_EXCHANGE, true, false);
    }

    /**
     * 延迟队列本身不消费业务，消息在这里停留 30 秒，
     * 过期后由 RabbitMQ 按死信规则转发到 travel.dlx。
     */
    @Bean
    public Queue delayQueue() {
        return QueueBuilder.durable(DELAY_QUEUE)
                .withArgument("x-message-ttl", DELAY_MILLISECONDS)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding delayBinding() {
        return BindingBuilder.bind(delayQueue()).to(delayExchange()).with("delay.event");
    }
}
