package moe.bemly.agriculture.iotservice.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.DeviceMapper;
import moe.bemly.agriculture.iotservice.service.DigitalTwinService;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.DeviceVo;
import moe.bemly.agriculture.vo.TwinSnapshotVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DigitalTwinServiceImpl implements DigitalTwinService {

    private static final Logger log = LoggerFactory.getLogger(DigitalTwinServiceImpl.class);

    @Resource
    private DeviceMapper deviceMapper;

    @Resource
    private RedisManager redisManager;

    @Resource
    private IJwtService jwtService;

    @Override
    public List<DeviceVo> listDevices(HttpServletRequest request) {
        QueryWrapper<Device> query = new QueryWrapper<>();
        query.select("id", "name", "device_key", "active", "tenant_id")
                .orderByAsc("id")
                .last("LIMIT 100");
        if (!isInternalUser()) {
            query.eq("tenant_id", currentSubjectId(request));
        }
        return deviceMapper.selectList(query).stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public TwinSnapshotVo latest(String deviceKey, HttpServletRequest request) {
        if (StringUtils.isEmpty(deviceKey)) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        QueryWrapper<Device> query = new QueryWrapper<>();
        query.eq("device_key", deviceKey);
        if (!isInternalUser()) {
            query.eq("tenant_id", currentSubjectId(request));
        }
        Device device = deviceMapper.selectOne(query);
        if (device == null) {
            throw new BusinessException(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(),
                    ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());
        }

        TwinSnapshotVo snapshot = new TwinSnapshotVo();
        snapshot.setDeviceId(device.getId());
        snapshot.setDeviceKey(device.getDeviceKey());
        snapshot.setDeviceName(device.getName());
        snapshot.setActive(device.getActive());
        snapshot.setReadAt(new Date());
        snapshot.setData(readLatestData(deviceKey));
        return snapshot;
    }

    private Map<String, Object> readLatestData(String deviceKey) {
        List<String> values = redisManager.listRange(RedisConstance.getHardwareDataPrefix() + deviceKey, 0, 0);
        if (values.isEmpty() || StringUtils.isEmpty(values.get(0))) {
            return Collections.emptyMap();
        }
        try {
            JSONObject data = JSONObject.parseObject(values.get(0));
            return data == null ? Collections.emptyMap() : data;
        } catch (RuntimeException error) {
            log.warn("数字孪生遥测数据解析失败, deviceKey={}", deviceKey);
            return Collections.emptyMap();
        }
    }

    private boolean isInternalUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream().anyMatch(authority -> {
            String value = authority.getAuthority();
            return "ROLE_admin".equals(value) || "ROLE_operator".equals(value);
        });
    }

    private String currentSubjectId(HttpServletRequest request) {
        return jwtService.getId(jwtService.getToken(request, "token"));
    }

    private DeviceVo toVo(Device device) {
        DeviceVo vo = new DeviceVo();
        vo.setId(device.getId());
        vo.setDeviceKey(device.getDeviceKey());
        vo.setName(device.getName());
        vo.setActive(device.getActive());
        vo.setTenantId(device.getTenantId());
        return vo;
    }
}
