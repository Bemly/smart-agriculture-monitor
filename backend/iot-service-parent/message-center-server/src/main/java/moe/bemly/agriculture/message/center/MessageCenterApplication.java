package moe.bemly.agriculture.message.center;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication
public class MessageCenterApplication {
 public static void main(String[] args){
  SpringApplication.run(MessageCenterApplication.class,args);
 }
}
