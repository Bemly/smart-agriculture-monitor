package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.DeviceMapper;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.vo.DeviceVo;
import moe.bemly.agriculture.vo.TwinSnapshotVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DigitalTwinServiceImplTest {

    @Mock
    private DeviceMapper deviceMapper;

    @Mock
    private RedisManager redisManager;

    @Mock
    private IJwtService jwtService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private DigitalTwinServiceImpl digitalTwinService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnSafeDeviceListForInternalUser() {
        authenticate("ROLE_admin");
        Device device = device("device-1", "tenant-1");
        when(deviceMapper.selectList(any())).thenReturn(Collections.singletonList(device));

        DeviceVo result = digitalTwinService.listDevices(request).get(0);

        assertEquals("device-1", result.getDeviceKey());
        assertFalse(result.toString().contains("device-secret"));
    }

    @Test
    void shouldRestrictTenantDeviceList() {
        authenticate("ROLE_TENANT");
        when(jwtService.getToken(request, "token")).thenReturn("token");
        when(jwtService.getId("token")).thenReturn("tenant-1");
        when(deviceMapper.selectList(any())).thenReturn(Collections.emptyList());

        digitalTwinService.listDevices(request);

        ArgumentCaptor<QueryWrapper> captor = ArgumentCaptor.forClass(QueryWrapper.class);
        verify(deviceMapper).selectList(captor.capture());
        assertTrue(captor.getValue().getSqlSegment().contains("tenant_id"));
    }

    @Test
    void shouldReadLatestTelemetrySnapshot() {
        authenticate("ROLE_admin");
        Device device = device("device-1", "tenant-1");
        when(deviceMapper.selectOne(any())).thenReturn(device);
        when(redisManager.listRange(eq("hardware:data:device-1"), eq(0L), eq(0L)))
                .thenReturn(Collections.singletonList("{\"air_temperature\":24.5,\"air_humidity\":61}"));

        TwinSnapshotVo result = digitalTwinService.latest("device-1", request);

        assertEquals("device-1", result.getDeviceKey());
        assertEquals(24.5, ((Number) result.getData().get("air_temperature")).doubleValue());
        assertEquals(61, ((Number) result.getData().get("air_humidity")).intValue());
    }

    @Test
    void shouldRejectDeviceOutsideTenantScope() {
        authenticate("ROLE_TENANT");
        when(jwtService.getToken(request, "token")).thenReturn("token");
        when(jwtService.getId("token")).thenReturn("tenant-2");
        when(deviceMapper.selectOne(any())).thenReturn(null);

        assertThrows(BusinessException.class, () -> digitalTwinService.latest("device-1", request));
    }

    @Test
    void shouldReturnEmptySnapshotForInvalidTelemetry() {
        authenticate("ROLE_admin");
        when(deviceMapper.selectOne(any())).thenReturn(device("device-1", "tenant-1"));
        when(redisManager.listRange(eq("hardware:data:device-1"), eq(0L), eq(0L)))
                .thenReturn(Collections.singletonList("not-json"));

        TwinSnapshotVo result = digitalTwinService.latest("device-1", request);

        assertTrue(result.getData().isEmpty());
    }

    private void authenticate(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "tester", null, Collections.singletonList(new SimpleGrantedAuthority(role))));
    }

    private Device device(String key, String tenantId) {
        Device device = new Device();
        device.setId(1L);
        device.setName("示例设备");
        device.setDeviceKey(key);
        device.setTenantId(tenantId);
        device.setActive(2);
        device.setDeviceSecret("device-secret");
        return device;
    }
}
