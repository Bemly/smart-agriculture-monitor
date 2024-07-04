package moe.bemly.agriculture.message.center.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootConfiguration
@ComponentScan(basePackages = {"moe.bemly.agriculture"})
@MapperScan(basePackages = {"moe.bemly.agriculture.message.center.mapper"})
public class AppConfig {

}
