package moe.bemly.agriculture.iotservice.config;

import moe.bemly.agriculture.iotservice.interceptor.GlobalInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurationSupport;

@SpringBootConfiguration
public class MvcConfig extends WebMvcConfigurationSupport {

    @Autowired
    private GlobalInterceptor globalInterceptor;

    @Override
    protected void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(globalInterceptor);
    }

    @Override
    protected void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**").addResourceLocations( "classpath:/static/");
        registry.addResourceHandler("swagger-ui.html").addResourceLocations( "classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**"). addResourceLocations( "classpath:/META-INF/resources/webjars/");
        super.addResourceHandlers(registry);
    }
}
