package moe.bemly.agriculture.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RepublishMessageRecoverer;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootConfiguration
@ConditionalOnProperty(prefix = "framework.enable",name = "rabbitMQ",havingValue = "true")
public class RabbitMQConfig {

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate rabbitTemplate = new RabbitTemplate();
        rabbitTemplate.setConnectionFactory(connectionFactory);
        rabbitTemplate.setMandatory(true);
        // confirm 与事务模式互斥；发送方必须获知 broker 的确认结果。
        rabbitTemplate.setChannelTransacted(false);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                log.error("消息投递未确认，correlationData={}, cause={}", correlationData, cause);
            }
        });
        rabbitTemplate.setReturnsCallback(returned -> log.error("消息无可路由队列，exchange={}, routingKey={}",
                returned.getExchange(), returned.getRoutingKey()));
        return rabbitTemplate;
    }

    @Bean
    public Queue hardwareBackData(){
      return new Queue("hardwareBackData");
    }

    @Bean
    public MessageRecoverer messageRecoverer(RabbitTemplate rabbitTemplate){
        return new RepublishMessageRecoverer(rabbitTemplate,"fanoutExceptionExchange","");
    }

    @Bean
    public FanoutExchange fanoutExceptionExchange(){
        return new FanoutExchange("fanoutExceptionExchange");
    }

    @Bean
    public Queue exceptionQueue(){
        return new Queue("exceptionQueue");
    }

    @Bean
    public Binding bindingExceptionChange(Queue exceptionQueue, FanoutExchange fanoutExceptionExchange){
        return BindingBuilder.bind(exceptionQueue).to(fanoutExceptionExchange);
    }

}
