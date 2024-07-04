package moe.bemly.agriculture.message.center.observer.data.base;

import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;

public interface Subject {

    void handler(MqttMessage mqttMessage);

}
