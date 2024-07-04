package moe.bemly.agriculture.message.center.service.impl;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.bo.HardwareMessageBo;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;
import moe.bemly.agriculture.message.center.service.MessageSaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MessageSaveServiceImpl implements MessageSaveService {

    @Autowired
    private RedisManager redisManager;

    @Override
    public void save(MqttMessage mqttMessage) {

        HardwareMessageBo hardwareMessageBo = JSON.parseObject(mqttMessage.getMessagePayload().getPayload().toString(), HardwareMessageBo.class);
        String deviceKey = hardwareMessageBo.getDevice();

        Map<String, String> data = hardwareMessageBo.getData();
        String val = JSON.toJSONString(data);

        String hashKey = RedisConstance.getHardwareDataPrefix() + deviceKey;

        // Redis 单写链路不需要数据库事务，容量控制由 Lua 原子完成。
        redisManager.trimListAndPush(hashKey, RedisConstance.getHardwareDataCount(), val);
    }
}
