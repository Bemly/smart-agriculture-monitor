package moe.bemly.agriculture.service.autoconfig;

import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.service.impl.JwtService;
import moe.bemly.agriculture.service.properties.JwtTokenProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtTokenProperties.class)
public class JwtServiceAutoConfiguration {

    @Bean
    public IJwtService jwtService(JwtTokenProperties jwtTokenProperties) {
        // 与令牌签发使用同一组启动约束，防止校验端无密钥运行。
        org.springframework.util.Assert.hasText(jwtTokenProperties.getSign(), "jwt.config.sign 必须配置");
        org.springframework.util.Assert.isTrue(jwtTokenProperties.getSign().length() >= 32,
                "jwt.config.sign 长度至少为 32 个字符");
        JwtService jwtService = new JwtService();
        jwtService.setExpire(jwtTokenProperties.getExpire());
        jwtService.setSign(jwtTokenProperties.getSign());
        return jwtService;
    }

}
