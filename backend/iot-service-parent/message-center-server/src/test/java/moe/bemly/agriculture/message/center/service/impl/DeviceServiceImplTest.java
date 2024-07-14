package moe.bemly.agriculture.message.center.service.impl;

import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mapper.DeviceMapper;
import moe.bemly.agriculture.message.center.mapper.ProductMapper;
import moe.bemly.agriculture.message.center.mqtt.MqttSendHandler;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.vo.CmdParamVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private MqttSendHandler mqttSendHandler;

    @Mock
    private DeviceMapper deviceMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private RedisManager redisManager;

    @InjectMocks
    private DeviceServiceImpl deviceService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldAllowInternalUserToControlTenantDevice() {
        authenticate("1", "ROLE_admin");
        when(deviceMapper.selectOne(any())).thenReturn(device("tenant-1"));
        when(productMapper.selectById(1L)).thenReturn(product());

        deviceService.sendCommand(command());

        verify(mqttSendHandler).sendToMqtt(eq("/qfjava/device/ctrl/device-1"), eq(1), anyString());
        verify(redisManager).addString(eq("device:send:command:device-1"), anyString(), anyLong(), any());
    }

    @Test
    void shouldRejectTenantControllingAnotherTenantDevice() {
        authenticate("tenant-2", "ROLE_TENANT");
        when(deviceMapper.selectOne(any())).thenReturn(device("tenant-1"));

        assertThrows(BusinessException.class, () -> deviceService.sendCommand(command()));

        verify(mqttSendHandler, never()).sendToMqtt(anyString(), anyInt(), anyString());
    }

    private void authenticate(String principal, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, Collections.singletonList(new SimpleGrantedAuthority(role))));
    }

    private Device device(String tenantId) {
        Device device = new Device();
        device.setId(1L);
        device.setDeviceKey("device-1");
        device.setTenantId(tenantId);
        device.setProductId(1L);
        return device;
    }

    private Product product() {
        Product product = new Product();
        product.setProductKey("product-1");
        return product;
    }

    private CmdParamVo command() {
        CmdParamVo command = new CmdParamVo();
        command.setDeviceKey("device-1");
        command.setDeviceSubCode(0);
        command.setCmdName("on_off");
        command.setValue("1");
        return command;
    }
}
