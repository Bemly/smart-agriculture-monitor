package moe.bemly.agriculture.message.center.service;

import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;

public interface MessageSaveService {

    void save(MqttMessage mqttMessage);

}
