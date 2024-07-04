package moe.bemly.agriculture.service.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt.config")
@Data
public class JwtTokenProperties {

    private String sign;

    private Integer expire;
}
