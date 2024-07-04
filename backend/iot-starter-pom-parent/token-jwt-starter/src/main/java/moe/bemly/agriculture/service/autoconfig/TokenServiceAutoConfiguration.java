package moe.bemly.agriculture.service.autoconfig;

import moe.bemly.agriculture.service.ITokenService;
import moe.bemly.agriculture.service.impl.TokenService;
import moe.bemly.agriculture.service.properties.JwtTokenProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(JwtTokenProperties.class)
public class TokenServiceAutoConfiguration {

    @Bean
    public ITokenService tokenService(JwtTokenProperties jwtTokenProperties) {
        // 密钥和有效期属于启动约束，缺失时直接失败，避免降级到不安全配置。
        org.springframework.util.Assert.hasText(jwtTokenProperties.getSign(), "jwt.config.sign 必须配置");
        org.springframework.util.Assert.isTrue(jwtTokenProperties.getSign().length() >= 32,
                "jwt.config.sign 长度至少为 32 个字符");
        org.springframework.util.Assert.isTrue(jwtTokenProperties.getExpire() != null
                && jwtTokenProperties.getExpire() > 0, "jwt.config.expire 必须为正数");
        TokenService tokenService = new TokenService();
        tokenService.setExpire(jwtTokenProperties.getExpire());
        tokenService.setSign(jwtTokenProperties.getSign());
        return tokenService;
    }

}
