package moe.bemly.agriculture.message.center.config;

import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.security.filter.MessageAuthFilter;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class MessageSecurityConfig {

    @Bean
    public SecurityFilterChain messageSecurityFilterChain(HttpSecurity http, IJwtService jwtService,
                                                           RedisManager redisManager) throws Exception {
        http.csrf().disable().cors().and().sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().authorizeRequests()
                // 设备认证是消息中心内部入口，控制指令仍必须通过 JWT 认证。
                .antMatchers("/iot/messageservice/**", "/actuator/health", "/actuator/health/**").permitAll()
                .anyRequest().authenticated()
                .and().addFilterBefore(new MessageAuthFilter(jwtService, redisManager),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
