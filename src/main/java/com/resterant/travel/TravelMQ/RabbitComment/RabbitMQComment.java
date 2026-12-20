package com.resterant.travel.TravelMQ.RabbitComment;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.resterant.travel.utils.RabbitMQConstants.*;

@Configuration
public class RabbitMQComment {
    @Bean//这个是评论交换机，评论不用担心并发，可以直接同步存数据库
    public FanoutExchange notificationCommentExchange() {
        return new FanoutExchange(NOTIFICATION_EXCHANGE_COMMENT);
    }

    @Bean
    public Queue notifyCommentQueue() {
        return QueueBuilder.durable(NOTIFY_COMMENT_QUEUE).build();
    }

    /** 方法名不能叫 notifyBinding，会和 RabbitMQLike 里的同名 Bean 冲突 */
    @Bean
    public Binding commentNotifyBinding() {
        return BindingBuilder.bind(notifyCommentQueue())
                .to(notificationCommentExchange());
    }


}
