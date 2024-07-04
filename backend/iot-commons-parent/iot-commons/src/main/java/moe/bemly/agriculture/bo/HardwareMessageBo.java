package moe.bemly.agriculture.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HardwareMessageBo {

    private String device;

    private String product_key;

    private String tenant_id;

    private Map<String, String> data = new HashMap<>();
}
