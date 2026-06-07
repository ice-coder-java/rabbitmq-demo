package com.itheima.publisher;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class PublisherApplicationTest {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    public void testSimpleQueue() {
        String message = "hello world";
        String queue = "simple.queue";
        rabbitTemplate.convertAndSend(queue, message);
    }

    @Test
    public void testWorkQueue() {
        String queue = "work.queue";
        for (int i = 1; i <= 50; i++) {
            String message = "hello world_" + i;
            rabbitTemplate.convertAndSend(queue, message);
        }
    }

    @Test
    public void testFanoutQueue() {
        String exchange = "hmall.fanout";
        String message = "hello world";
        rabbitTemplate.convertAndSend(exchange, null, message);
    }

    @Test
    public void testDirectQueue() {
        String exchange = "hmall.direct";
        String message = "hello world";
        rabbitTemplate.convertAndSend(exchange, "blue", message);
    }

    @Test
    public void testTopicQueue() {
        String exchange = "hmall.topic";
        String message = "hello world";
        rabbitTemplate.convertAndSend(exchange, "japan.news", message);
    }

    @Test
    public void testObjrctQueue() {
        String queue = "object.queue";
        Map<String, String> message = new HashMap<>();
        message.put("name", "张三");
        message.put("age", "18");
        rabbitTemplate.convertAndSend(queue, message);
    }

    @Test
    public void testConfirmCallback() throws InterruptedException {
        CorrelationData cd = new CorrelationData(UUID.randomUUID().toString());
        cd.getFuture().addCallback(new ListenableFutureCallback<CorrelationData.Confirm>() {
            @Override
            public void onFailure(Throwable ex) {
                log.error("spring amqp 异常", ex);
            }

            @Override
            public void onSuccess(CorrelationData.Confirm result) {
                if (result.isAck()) {
                    log.info("消息发送成功");
                } else {
                    log.error("消息发送失败");
                    log.error("描述：{}", result.getReason());
                }
            }
        });

        String exchange = "hmall.direct";
        String message = "hello world";
        rabbitTemplate.convertAndSend(exchange, "blue22", message, cd);
        Thread.sleep(2000);
    }

    @Test
    public void testSendDelayMessage() {
        rabbitTemplate.convertAndSend("normal.direct", "hi", "hello world", new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                message.getMessageProperties().setExpiration("5000");
                return message;
            }
        });
    }

    @Test
    public void testSendDelayMessageByPlugin() {
        rabbitTemplate.convertAndSend("delay.direct", "hi", "hello world", new MessagePostProcessor() {
            @Override
            public Message postProcessMessage(Message message) throws AmqpException {
                message.getMessageProperties().setDelay(5000);
                return message;
            }
        });
    }
}