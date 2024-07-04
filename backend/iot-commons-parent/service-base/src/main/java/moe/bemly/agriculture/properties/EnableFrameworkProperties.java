package moe.bemly.agriculture.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "framework.enable")
@Data
public class EnableFrameworkProperties {

    private Boolean mybatisplus=false;

    private Boolean redis=false;

    private Boolean rabbitmq=false;

}
