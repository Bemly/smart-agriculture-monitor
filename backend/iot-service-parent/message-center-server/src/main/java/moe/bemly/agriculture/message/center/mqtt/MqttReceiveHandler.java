package moe.bemly.agriculture.message.center.mqtt;

import com.alibaba.fastjson2.JSON;
import moe.bemly.agriculture.manager.RabbitMQManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.MessageHandler;

@Configuration
public class MqttReceiveHandler {

    @Autowired
    private RabbitMQManager rabbitMQManager;

    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler handlerValue() {
        return message -> {
            // 入站处理保持同步，投递异常返回 MQTT 适配器而不是丢失于线程池。
            rabbitMQManager.sendToWork("hardwareBackData", JSON.toJSONString(message));
        };
    }
}
