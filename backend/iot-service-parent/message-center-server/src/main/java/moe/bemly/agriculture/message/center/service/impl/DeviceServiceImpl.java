package moe.bemly.agriculture.message.center.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.constance.DeviceConstance;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.message.center.mapper.DeviceMapper;
import moe.bemly.agriculture.message.center.mapper.ProductMapper;
import moe.bemly.agriculture.message.center.mqtt.MqttSendHandler;
import moe.bemly.agriculture.message.center.service.DeviceService;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.pojo.DeviceCmd;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.CmdParamVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Autowired
    private MqttSendHandler mqttSendHandler;

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private RedisManager redisManager;

    @Override
    public void sendCommand(CmdParamVo cmdParamVo) {
        if (cmdParamVo == null || StringUtils.isEmpty(cmdParamVo.getValue())
                || StringUtils.isEmpty(cmdParamVo.getCmdName()) || StringUtils.isEmpty(cmdParamVo.getDeviceKey())
                || cmdParamVo.getDeviceSubCode() == null) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        QueryWrapper<Device> deviceQueryWrapper = new QueryWrapper<>();
        deviceQueryWrapper.eq("device_key", cmdParamVo.getDeviceKey());
        Device device = deviceMapper.selectOne(deviceQueryWrapper);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String tenantId = String.valueOf(authentication.getPrincipal());
        if (device == null || (!isInternalUser(authentication) && !StringUtils.equals(tenantId, device.getTenantId()))) {
            throw new BusinessException(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(),
                    ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());
        }

        Product product = productMapper.selectById(device.getProductId());
        if (product == null) {
            throw new BusinessException(ResponseCode.PRODUCT_KEY_EXCEPTION.getCode(),
                    ResponseCode.PRODUCT_KEY_EXCEPTION.getMessage());
        }

        String topicName = DeviceConstance.getDeviceCtrlTopicPrefix() + cmdParamVo.getDeviceKey();
        // 发送异常直接返回调用方，避免自动重试造成控制命令重复执行。
        mqttSendHandler.sendToMqtt(topicName, 1, JSON.toJSONString(cmdParamVo));

        DeviceCmd deviceCmd = new DeviceCmd();
        deviceCmd.setDeviceKey(device.getDeviceKey());
        deviceCmd.setCmdName(cmdParamVo.getCmdName());
        deviceCmd.setId(String.valueOf(device.getId()));
        deviceCmd.setDeviceSubCode(cmdParamVo.getDeviceSubCode());
        deviceCmd.setValue(cmdParamVo.getValue());
        deviceCmd.setTenantId(device.getTenantId());
        deviceCmd.setProductKey(product.getProductKey());

        String key = RedisConstance.getDeviceSendCommandPrefix() + cmdParamVo.getDeviceKey();
        redisManager.addString(key, JSON.toJSONString(deviceCmd), 30L, TimeUnit.DAYS);
    }

    private boolean isInternalUser(Authentication authentication) {
        return authentication.getAuthorities().stream().anyMatch(authority -> {
            String value = authority.getAuthority();
            return "ROLE_admin".equals(value) || "ROLE_operator".equals(value);
        });
    }
}
