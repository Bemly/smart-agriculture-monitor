package moe.bemly.agriculture.security.entity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultPasswordEncoder extends BCryptPasswordEncoder implements PasswordEncoder {
    // 全系统统一使用带盐的 BCrypt，避免应用层重复实现口令校验。
}
