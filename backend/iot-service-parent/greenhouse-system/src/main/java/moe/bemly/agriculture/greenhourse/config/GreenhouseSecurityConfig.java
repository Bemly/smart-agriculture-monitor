package moe.bemly.agriculture.greenhourse.config;

import moe.bemly.agriculture.security.filter.JwtAuthenticationFilter;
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
public class GreenhouseSecurityConfig {

    @Bean
    public SecurityFilterChain greenhouseSecurityFilterChain(HttpSecurity http, IJwtService jwtService) throws Exception {
        // 设备控制服务不建立会话，所有业务请求均校验 JWT。
        http.csrf().disable().cors().and().sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().authorizeRequests()
                .antMatchers("/actuator/health", "/actuator/health/**").permitAll()
                .anyRequest().authenticated()
                .and().addFilterBefore(new JwtAuthenticationFilter(jwtService),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
