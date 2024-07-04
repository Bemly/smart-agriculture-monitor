
package moe.bemly.agriculture.message.center.mqtt.data;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public enum MessageType {
    OPC_UA,
    OPC_DA,
    MODBUS,
    PLC,
    SERIAL,
    SOCKET,
    MQTT,
    HEARTBEAT,
    DEFAULT
}
