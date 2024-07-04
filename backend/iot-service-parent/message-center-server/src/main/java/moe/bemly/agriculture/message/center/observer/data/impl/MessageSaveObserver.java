package moe.bemly.agriculture.message.center.observer.data.impl;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.bo.HardwareMessageBo;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;
import moe.bemly.agriculture.message.center.observer.data.base.HardwareDataReceiveHandlerObserver;
import moe.bemly.agriculture.message.center.service.MessageSaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MessageSaveObserver implements HardwareDataReceiveHandlerObserver {

    @Autowired
    private MessageSaveService messageSaveService;

    @Override
    public void handler(MqttMessage mqttMessage) {
        messageSaveService.save(mqttMessage);
    }
}
