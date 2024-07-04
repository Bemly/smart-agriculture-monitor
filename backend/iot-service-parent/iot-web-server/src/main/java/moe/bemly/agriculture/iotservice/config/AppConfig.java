package moe.bemly.agriculture.iotservice.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootConfiguration
@ComponentScan("moe.bemly.agriculture")
@MapperScan(basePackages = {"moe.bemly.agriculture.iotservice.mapper"})
@EnableTransactionManagement
@EnableAspectJAutoProxy
public class AppConfig {
}
