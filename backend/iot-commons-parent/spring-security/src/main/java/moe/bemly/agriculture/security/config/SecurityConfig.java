package moe.bemly.agriculture.security.config;

import moe.bemly.agriculture.security.filter.AuthFilter;
import moe.bemly.agriculture.security.filter.LoginFilter;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import moe.bemly.agriculture.security.status.AbstractUserStatus;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.service.ITokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.logout.LogoutHandler;

@SpringBootConfiguration
@ConditionalOnProperty(name = "framework.enable.security", havingValue = "true")
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private LogoutHandler logoutHandler;

    @Autowired
    private ITokenService tokenService;

    @Autowired
    private IJwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AbstractUserStatus abstractUserStatus;

    @Autowired(required = false)
    private AbstractRedisVisite abstractRedisVisite;

    @Override
    protected void configure(HttpSecurity http) throws Exception {

        http.authorizeRequests()
                // 仅放行登录、注册和文档资源，业务接口默认要求认证。
                .antMatchers(HttpMethod.POST, "/iotservice/user/login", "/iotservice/tenant/api/register").permitAll()
                .antMatchers("/swagger-ui.html", "/swagger-ui/*", "/swagger-resources/**",
                        "/v2/api-docs", "/v3/api-docs", "/webjars/**", "/actuator/health", "/actuator/health/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .cors()
                .and()
                .csrf()
                .disable();

        http.exceptionHandling()
                .authenticationEntryPoint(authenticationEntryPoint)
                .and()
                .logout()
                .logoutUrl("/user/logout")
                .addLogoutHandler(logoutHandler)
                .and()
                .addFilter(new LoginFilter(authenticationManager(), tokenService,abstractRedisVisite))
                .addFilter(new AuthFilter(authenticationManager(), tokenService,jwtService,abstractUserStatus,abstractRedisVisite))
                .httpBasic();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
        super.configure(auth);
    }

    @Override
    public void configure(WebSecurity web) throws Exception {

        web.ignoring().antMatchers("/iot/messageservice/**");

        web.ignoring().antMatchers("/swagger-ui.html",
                "/swagger-ui/*",
                "/swagger-resources/**",
                "/v2/api-docs",
                "/v3/api-docs",
                "/webjars/**",
                "/actuator/health",
                "/actuator/health/**");
    }

}
