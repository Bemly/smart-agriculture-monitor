package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.pojo.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// 覆盖口令更新最容易回归的“空值不覆盖、非空重新编码”分支。
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldKeepPasswordUnchangedWhenEmpty() {
        User user = new User();
        user.setId(1L);
        user.setPassword("");

        userService.updateByUserId(user);

        verify(passwordEncoder, never()).encode(any());
        verify(userMapper).updateById(user);
    }

    @Test
    void shouldEncodePasswordWhenProvided() {
        User user = new User();
        user.setId(1L);
        user.setPassword("new-value");
        when(passwordEncoder.encode("new-value")).thenReturn("encoded-value");

        userService.updateByUserId(user);

        verify(passwordEncoder).encode("new-value");
        verify(userMapper).updateById(user);
    }
}
