package com.itheima.consumer.mq;

import lombok.extern.slf4j.Slf4j;
import org.assertj.core.api.LocalTimeAssert;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Map;

@Component
@Slf4j
public class SpringRabbitListener {

    /*@RabbitListener(queues = "simple.queue")
    public void onMessage(String message) {
        log.info("接收到消息：{}", message);
        throw new RuntimeException("故意抛出一个异常");
    }*/
    @RabbitListener(queues = "simple.queue")
    public void onMessage(Message message) {
        log.info("接收到消息：{}", message);
        log.info("消息内容：{}", new String(message.getBody()));
        log.info("ID：{}", message.getMessageProperties().getMessageId());
    }

    @RabbitListener(queues = "work.queue")
    public void listenWorkQueue1(String message) throws InterruptedException {
        System.out.println("消费者1号：" + message + "," + LocalTime.now());
        Thread.sleep(25);
    }

    @RabbitListener(queues = "work.queue")
    public void listenWorkQueue2(String message) throws InterruptedException {
        System.err.println("消费者2号：" + message + "," + LocalTime.now());
        Thread.sleep(200);
    }

    @RabbitListener(queues = "fanout.queue1")
    public void listenFanoutQueue1(String message) throws InterruptedException {
        System.err.println("消费者1号：" + message + "," + LocalTime.now());
    }

    @RabbitListener(queues = "fanout.queue2")
    public void listenFanoutQueue2(String message) throws InterruptedException {
        System.err.println("消费者2号：" + message + "," + LocalTime.now());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.queue1"),
            exchange = @Exchange(name = "hmall.direct", type = ExchangeTypes.DIRECT),
            key = {"red", "blue"}
    ))
    public void listenDirectQueue1(String message) throws InterruptedException {
        System.err.println("消费者1号：" + message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.queue2"),
            exchange = @Exchange(name = "hmall.direct", type = ExchangeTypes.DIRECT),
            key = {"red", "yellow"}
    ))
    public void listenDirectQueue2(String message) throws InterruptedException {
        System.err.println("消费者2号：" + message);
    }

    @RabbitListener(queues = "topic.queue1")
    public void listenTopicQueue1(String message) throws InterruptedException {
        System.err.println("消费者1号：" + message);
    }

    @RabbitListener(queues = "topic.queue2")
    public void listenTopicQueue2(String message) throws InterruptedException {
        System.err.println("消费者2号：" + message);
    }

    @RabbitListener(queues = "object.queue")
    public void listenObjectQueue2(Map<String, String> message) throws InterruptedException {
        System.err.println("消费者2号：" + message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "dlx.queue"),
            exchange = @Exchange(name = "dlx.direct", type = ExchangeTypes.DIRECT),
            key = {"hi"}
    ))
    public void listenDlxQueue(String message) throws InterruptedException {
        log.info("dlx.queue 接收到消息：{}", message);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "delay.queue"),
            exchange = @Exchange(name = "delay.direct", type = ExchangeTypes.DIRECT, delayed = "true"),
            key = {"hi"}
    ))
    public void listenDelayQueue(String message) throws InterruptedException {
        log.info("delay.queue 接收到消息：{}", message);
    }
}
