package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.iotservice.mapper.RoleMapper;
import moe.bemly.agriculture.iotservice.mapper.RoleMenuMapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.iotservice.mapper.UserRoleMapper;
import moe.bemly.agriculture.pojo.Role;
import moe.bemly.agriculture.pojo.User;
import moe.bemly.agriculture.pojo.UserRole;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleMapper roleMapper;
    @Mock
    private RoleMenuMapper roleMenuMapper;
    @Mock
    private UserRoleMapper userRoleMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private AbstractRedisVisite abstractRedisVisite;
    @InjectMocks
    private RoleServiceImpl roleService;

    @Test
    void shouldDeleteBothRoleAssociations() {
        Role role = new Role();
        role.setId(2L);
        role.setName("operator");
        when(roleMapper.selectById(2L)).thenReturn(role);
        UserRole userRole = new UserRole();
        userRole.setUserId(7L);
        when(userRoleMapper.selectList(any())).thenReturn(Collections.singletonList(userRole));
        User user = new User();
        user.setUserName("demo-user");
        when(userMapper.selectById(7L)).thenReturn(user);

        roleService.deleteById(2L);

        // 两张关联表都必须清理，避免悬空权限引用。
        verify(roleMenuMapper).delete(any());
        verify(userRoleMapper).delete(any());
        verify(abstractRedisVisite).deleteRoleAndPermFromRedis("demo-user");
        verify(roleMapper).deleteById(2L);
    }
}
