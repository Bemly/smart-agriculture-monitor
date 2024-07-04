package moe.bemly.agriculture.message.center.observer.data.impl;

import moe.bemly.agriculture.message.center.mqtt.data.MqttMessage;
import moe.bemly.agriculture.message.center.observer.data.base.HardwareDataReceiveHandlerObserver;
import moe.bemly.agriculture.message.center.observer.data.base.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SubjectImpl implements Subject {

    @Autowired
    private List<HardwareDataReceiveHandlerObserver> hardwareDataReceiveHandlerObserverList;

    @Override
    public void handler(MqttMessage mqttMessage) {

        for (int i = 0; i < hardwareDataReceiveHandlerObserverList.size(); i++) {

            HardwareDataReceiveHandlerObserver observer = hardwareDataReceiveHandlerObserverList.get(i);
            if(null!=observer){
               observer.handler(mqttMessage);
            }
        }
    }

}
