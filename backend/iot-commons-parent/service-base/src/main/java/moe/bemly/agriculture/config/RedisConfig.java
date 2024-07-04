package moe.bemly.agriculture.config;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@SpringBootConfiguration
@ConditionalOnProperty(prefix = "framework.enable",name = "redis",havingValue = "true")
public class RedisConfig {

     @Bean
     public RedisTemplate redisTemplate(RedisConnectionFactory redisConnectionFactory){
      RedisTemplate<Object, Object> redisTemplate = new RedisTemplate<>();
      redisTemplate.setConnectionFactory(redisConnectionFactory);
      redisTemplate.setKeySerializer(new StringRedisSerializer());
      redisTemplate.setValueSerializer(new StringRedisSerializer());
      redisTemplate.setHashKeySerializer(new StringRedisSerializer());
      redisTemplate.setHashValueSerializer(new StringRedisSerializer());
      // 普通模板不开启事务；跨命令一致性由 Lua 脚本保证。
      redisTemplate.setEnableTransactionSupport(false);
      return redisTemplate;
     }

}
