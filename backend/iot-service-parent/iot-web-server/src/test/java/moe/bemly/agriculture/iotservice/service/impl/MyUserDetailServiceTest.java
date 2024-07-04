package moe.bemly.agriculture.iotservice.service.impl;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.iotservice.mapper.UserMapper;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.security.entity.SecurityUser;
import moe.bemly.agriculture.vo.LoginVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MyUserDetailServiceTest {

    @Mock
    private UserMapper userMapper;
    @Mock
    private TenantMapper tenantMapper;
    @InjectMocks
    private MyUserDetailService userDetailService;

    @Test
    void shouldRejectPendingTenant() {
        Tenant tenant = new Tenant();
        tenant.setEnable(1);
        tenant.setAuditStatus(0);
        when(tenantMapper.selectOne(any())).thenReturn(tenant);

        assertThrows(UsernameNotFoundException.class,
                () -> userDetailService.loadUserByUsername(loginJson()));
    }

    @Test
    void shouldAssignTenantRoleOnlyAfterApproval() {
        Tenant tenant = new Tenant();
        tenant.setId("tenant-id");
        tenant.setName("tenant-name");
        tenant.setPwd("encoded-value");
        tenant.setEnable(1);
        tenant.setAuditStatus(1);
        when(tenantMapper.selectOne(any())).thenReturn(tenant);

        SecurityUser user = (SecurityUser) userDetailService.loadUserByUsername(loginJson());

        // 审核通过后才授予租户角色，且不继承后台管理权限。
        assertEquals(1, user.getRoleAndPermList().size());
        assertTrue(user.getRoleAndPermList().contains("ROLE_TENANT"));
    }

    private String loginJson() {
        LoginVo login = new LoginVo();
        login.setType(1);
        login.setUsername("tenant-name");
        login.setPassword("raw-value");
        return JSON.toJSONString(login);
    }
}
