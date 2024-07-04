package moe.bemly.agriculture.message.center.listener;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mqtt.data.MessageHeader;
import moe.bemly.agriculture.message.center.mqtt.data.MessagePayload;
import moe.bemly.agriculture.message.center.mqtt.data.MessageType;
import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;
import moe.bemly.agriculture.message.center.observer.data.base.Subject;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class HardWardDataListener {

    private static final String IDEMPOTENCY_PREFIX = "rabbit:processed:";
    private static final long IDEMPOTENCY_TTL_HOURS = 24;

    @Autowired
    private Subject subject;

    @Autowired
    private RedisManager redisManager;

    @RabbitListener(queues = {"hardwareBackData"})
    public void receive(byte[] data, Message message, Channel channel) throws java.io.IOException {
        long tag = message.getMessageProperties().getDeliveryTag();
        String messageId = message.getMessageProperties().getMessageId();
        String key = null;
        try {
            JSONObject jsonObject = JSON.parseObject(new String(data, StandardCharsets.UTF_8));
            MessageHeader messageHeader = wrapMessageHeader(jsonObject);
            MessagePayload messagePayload = wrapMessagePayload(jsonObject);
            if (messageHeader == null || messagePayload == null || messagePayload.getPayload() == null) {
                throw new IllegalArgumentException("消息结构不完整");
            }

            String businessId = messageHeader.getId();
            messageId = businessId == null || businessId.trim().isEmpty() ? messageId : businessId;
            if (messageId == null || messageId.trim().isEmpty()) {
                throw new IllegalArgumentException("消息缺少幂等标识");
            }
            key = IDEMPOTENCY_PREFIX + messageId;

            // 先占位再去重；失败时释放占位，允许 broker 重投。
            if (!redisManager.setIfAbsent(key, "1", IDEMPOTENCY_TTL_HOURS, TimeUnit.HOURS)) {
                channel.basicAck(tag, false);
                return;
            }

            subject.handler(new MqttMessage(messageHeader, messagePayload));
            // 仅在全部观察者成功后确认，异常进入 NACK 重投路径。
            channel.basicAck(tag, false);
        } catch (Exception err) {
            if (key != null) {
                redisManager.delete(key);
            }
            log.error("硬件消息处理失败，messageId={}, deliveryTag={}", messageId, tag, err);
            // 结构错误直接拒绝，业务处理失败才重投。
            channel.basicNack(tag, false, key != null);
        }
    }

    private MessagePayload wrapMessagePayload(JSONObject jsonObject) {
        JSONObject payload = jsonObject.getJSONObject("payload");
        if (payload == null) {
            return null;
        }
        MessagePayload messagePayload = new MessagePayload();
        messagePayload.setMessageType(MessageType.MQTT);
        messagePayload.setPayload(payload.toString());
        return messagePayload;
    }

    private MessageHeader wrapMessageHeader(JSONObject jsonObject) {
        JSONObject headers = jsonObject.getJSONObject("headers");
        if (headers == null) {
            return null;
        }
        MessageHeader messageHeader = new MessageHeader();
        messageHeader.setMqttReceivedRetained(headers.getBoolean("mqtt_receivedRetained"));
        messageHeader.setMqttId(headers.getInteger("mqtt_id"));
        messageHeader.setTimestamp(headers.getLong("timestamp"));
        messageHeader.setMqttDuplicate(headers.getBoolean("mqtt_duplicate"));
        messageHeader.setMqttReceivedQos(headers.getInteger("mqtt_receivedQos"));
        messageHeader.setMqttReceivedTopic(headers.getString("mqtt_receivedTopic"));
        messageHeader.setId(headers.getString("id"));
        return messageHeader;
    }
}
