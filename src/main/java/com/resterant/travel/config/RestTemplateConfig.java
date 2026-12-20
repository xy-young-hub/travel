package com.resterant.travel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置类
 *
 * 之前是 new RestTemplate() —— 连接/读取超时都是「无限」，
 * 一旦 agent 卡住，Tomcat 线程会被无限期占着。这里显式设置超时，
 * 配合 AiService 里的重试策略使用。
 */
@Configuration
public class RestTemplateConfig {

    /** 建立连接超时：3 秒（本机 agent，正常是毫秒级） */
    private static final int CONNECT_TIMEOUT_MS = 3_000;

    /** 读取超时：120 秒（行程生成可能要几十秒） */
    private static final int READ_TIMEOUT_MS = 120_000;

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(CONNECT_TIMEOUT_MS);
        factory.setReadTimeout(READ_TIMEOUT_MS);
        return new RestTemplate(factory);
    }
}
