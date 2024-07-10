package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.TenantMapper;
import moe.bemly.agriculture.pojo.Tenant;
import moe.bemly.agriculture.vo.TenantVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantServiceImplTest {

    @Mock
    private TenantMapper tenantMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TenantServiceImpl tenantService;

    @Test
    void shouldMapTenantListWithoutCredentials() {
        Tenant tenant = tenant("tenant-1", 0);
        when(tenantMapper.selectPage(any(), any())).thenAnswer(invocation -> {
            Page<Tenant> page = invocation.getArgument(0);
            page.setRecords(Collections.singletonList(tenant));
            page.setTotal(1);
            return page;
        });

        IPage<TenantVo> result = tenantService.listByPage(1, 10, null, null, 0);

        assertEquals(1, result.getTotal());
        TenantVo vo = result.getRecords().get(0);
        assertEquals("tenant-1", vo.getId());
        assertEquals("示例租户", vo.getName());
        assertEquals("示例公司", vo.getCompanyName());
        assertEquals(Integer.valueOf(0), vo.getAuditStatus());
        assertFalse(vo.toString().contains("REDACTED_PASSWORD_HASH"));
        assertFalse(vo.toString().contains("REDACTED_ACCESS"));
    }

    @Test
    void shouldEnableTenantWhenAuditApproved() {
        Tenant tenant = tenant("tenant-1", 0);
        when(tenantMapper.selectById("tenant-1")).thenReturn(tenant);
        when(tenantMapper.updateById(tenant)).thenReturn(1);

        tenantService.audit("tenant-1", 1);

        assertEquals(Integer.valueOf(1), tenant.getAuditStatus());
        assertEquals(Integer.valueOf(1), tenant.getEnable());
        verify(tenantMapper).updateById(tenant);
    }

    @Test
    void shouldDisableTenantWhenAuditRejected() {
        Tenant tenant = tenant("tenant-1", 0);
        when(tenantMapper.selectById("tenant-1")).thenReturn(tenant);
        when(tenantMapper.updateById(tenant)).thenReturn(1);

        tenantService.audit("tenant-1", 2);

        assertEquals(Integer.valueOf(2), tenant.getAuditStatus());
        assertEquals(Integer.valueOf(2), tenant.getEnable());
        verify(tenantMapper).updateById(tenant);
    }

    @Test
    void shouldRejectRepeatedAudit() {
        Tenant tenant = tenant("tenant-1", 1);
        when(tenantMapper.selectById("tenant-1")).thenReturn(tenant);

        assertThrows(BusinessException.class, () -> tenantService.audit("tenant-1", 2));
    }

    @Test
    void shouldRejectInvalidAuditStatus() {
        assertThrows(BusinessException.class, () -> tenantService.audit("tenant-1", 3));
    }

    private Tenant tenant(String id, int auditStatus) {
        Tenant tenant = new Tenant();
        tenant.setId(id);
        tenant.setName("示例租户");
        tenant.setCompanyName("示例公司");
        tenant.setPwd("REDACTED_PASSWORD_HASH");
        tenant.setAccessKey("REDACTED_ACCESS_KEY");
        tenant.setAccessSecurit("REDACTED_ACCESS_SECRET");
        tenant.setAuditStatus(auditStatus);
        tenant.setEnable(2);
        tenant.setVersion(0);
        return tenant;
    }
}
