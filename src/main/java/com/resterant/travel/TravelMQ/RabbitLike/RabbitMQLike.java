package com.resterant.travel.TravelMQ.RabbitLike;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.resterant.travel.utils.RabbitMQConstants.*;

/**
 * RabbitMQ 配置类
 */
@Configuration
public class RabbitMQLike {
    

    @Bean//交换机和队列都是每次启动时创建一个对象，然后方式对象去mq看看交换机或者队列是否存在，
    // 不存在才会创建，存在则不会创建
    public FanoutExchange notificationLikeExchange() {
        return new FanoutExchange(NOTIFICATION_EXCHANGE_LIKE);
    }//这个是点赞交换机，点赞要多一个队列是存数据库的，因为点赞先存的redis

    /**
     * 数据库落盘队列
     */
    @Bean
    public Queue dbQueue() {
        return QueueBuilder.durable(DB_QUEUE).build();
    }
    
    /**
     * 创建异步通知队列
     */
    @Bean
    public Queue notifyLikeQueue() {
        return QueueBuilder.durable(NOTIFY_LIKE_QUEUE).build();
    }


    @Bean//数据库落盘绑定
    public Binding dbBinding() {
        return BindingBuilder.bind(dbQueue())
                .to(notificationLikeExchange());
    }
    @Bean//异步通知绑定
    public Binding likeNotifyBinding() {
        return BindingBuilder.bind(notifyLikeQueue())
                .to(notificationLikeExchange());
    }


}
