package moe.bemly.agriculture.message.center.observer.data.base;

import moe.bemly.agriculture.message.center.mqtt.data.MessagePayload;
import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;

public interface HardwareDataReceiveHandlerObserver {

    void handler(MqttMessage mqttMessage);
}
