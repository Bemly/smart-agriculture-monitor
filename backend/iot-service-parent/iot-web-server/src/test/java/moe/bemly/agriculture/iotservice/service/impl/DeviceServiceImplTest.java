package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.bo.HardwareDataPageBo;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.DeviceMapper;
import moe.bemly.agriculture.iotservice.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.iotservice.mapper.ProductMapper;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.service.IJwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceImplTest {

    @Mock
    private DeviceMapper deviceMapper;
    @Mock
    private DeviceTopicMapper deviceTopicMapper;
    @Mock
    private ProductMapper productMapper;
    @Mock
    private RedisManager redisManager;
    @Mock
    private IJwtService jwtService;
    @InjectMocks
    private DeviceServiceImpl deviceService;

    @Test
    void shouldRejectDataFromAnotherTenant() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtService.getToken(request, "token")).thenReturn("signed-token");
        when(jwtService.getId("signed-token")).thenReturn("current-tenant");
        when(deviceMapper.selectCount(any())).thenReturn(0L);

        assertThrows(BusinessException.class,
                () -> deviceService.listDeviceHardwareData(1, 10, "device-key", request));

        // 租户不匹配时不得读取 Redis 中的硬件数据。
        verify(redisManager, never()).listRange(any(), anyLong(), anyLong());
    }

    @Test
    void shouldReadOwnDeviceData() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        when(jwtService.getToken(request, "token")).thenReturn("signed-token");
        when(jwtService.getId("signed-token")).thenReturn("current-tenant");
        when(deviceMapper.selectCount(any())).thenReturn(1L);
        when(redisManager.countList(any())).thenReturn(1L);
        when(redisManager.listRange(any(), anyLong(), anyLong())).thenReturn(Collections.singletonList("{}"));

        HardwareDataPageBo result = deviceService.listDeviceHardwareData(1, 10, "device-key", request);

        assertEquals(Integer.valueOf(1), result.getTotal());
    }
}
