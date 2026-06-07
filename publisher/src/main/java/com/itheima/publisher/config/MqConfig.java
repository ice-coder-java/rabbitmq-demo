package com.itheima.publisher.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
@Slf4j
public class MqConfig {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @PostConstruct
    public void init() {
        rabbitTemplate.setReturnsCallback(new RabbitTemplate.ReturnsCallback() {
            @Override
            public void returnedMessage(ReturnedMessage returnedMessage) {
                log.error("消息发送失败");
                log.error("消息：{}", returnedMessage.getMessage());
                log.error("描述：{}", returnedMessage.getReplyText());
                log.error("路由键：{}", returnedMessage.getRoutingKey());
                log.error("交换机：{}", returnedMessage.getExchange());
                log.error("状态码：{}", returnedMessage.getReplyCode());
            }
        });
    }
}
