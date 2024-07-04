
package moe.bemly.agriculture.message.center.mqtt.data;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class MessagePayload {
    private String payload;
    private MessageType messageType;

    public MessagePayload() {
        this.messageType = MessageType.DEFAULT;
    }

    public MessagePayload(String payload, MessageType messageType) {
        this.payload = payload;
        this.messageType = messageType;
    }
}
