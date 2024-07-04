package moe.bemly.agriculture.manager;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class RabbitMQManager {

    @Resource
    private RabbitTemplate rabbitTemplate;

    public void sendToWork(String queueName, String msg) {
        String messageId = UUID.randomUUID().toString();
        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        properties.setMessageId(messageId);
        Message message = new Message(msg.getBytes(StandardCharsets.UTF_8), properties);

        rabbitTemplate.send(queueName, message);
        // 上游必须等待 broker confirm，避免异步任务吞掉投递失败。
        if (!rabbitTemplate.waitForConfirms(5_000L)) {
            throw new IllegalStateException("消息投递确认超时");
        }
    }
}
