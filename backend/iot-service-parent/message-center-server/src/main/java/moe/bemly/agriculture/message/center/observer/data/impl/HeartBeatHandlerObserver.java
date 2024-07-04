package moe.bemly.agriculture.message.center.observer.data.impl;

import com.alibaba.fastjson2.JSON;
import moe.bemly.agriculture.bo.HardwareMessageBo;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;
import moe.bemly.agriculture.message.center.observer.data.base.HardwareDataReceiveHandlerObserver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class HeartBeatHandlerObserver implements HardwareDataReceiveHandlerObserver {

    @Autowired
    private RedisManager redisManager;

    @Override
    public void handler(MqttMessage mqttMessage) {

        String payload = mqttMessage.getMessagePayload().getPayload();

        HardwareMessageBo hardwareMessageBo = JSON.parseObject(payload, HardwareMessageBo.class);

        String device = hardwareMessageBo.getDevice();

        long currentTimeMillis = System.currentTimeMillis();

        redisManager.addHash(RedisConstance.getHeartBeat(),device,currentTimeMillis);
        log.info("device:{}维护心跳信号成功",device);
    }
}
