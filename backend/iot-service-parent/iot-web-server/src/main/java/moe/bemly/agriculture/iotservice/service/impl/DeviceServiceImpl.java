package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.bo.HardwareDataPageBo;
import moe.bemly.agriculture.constance.DeviceConstance;
import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.iotservice.mapper.ProductMapper;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.iotservice.mapper.DeviceMapper;
import moe.bemly.agriculture.iotservice.service.DeviceService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.DeviceTopic;
import moe.bemly.agriculture.pojo.Product;
import moe.bemly.agriculture.utils.RandomUtils;
import moe.bemly.agriculture.utils.StringUtils;
import io.lettuce.core.api.sync.RedisAclCommands;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceMapper, Device> implements DeviceService {

    @Resource
    private DeviceMapper deviceMapper;

    @Resource
    private DeviceTopicMapper deviceTopicMapper;

    @Resource
    private ProductMapper productMapper;

    @Resource
    private IJwtService jwtService;

    @Autowired
    private RedisManager redisManager;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDevice(Device device, HttpServletRequest req) {

        if(null==device|| StringUtils.isEmpty(device.getName())||null==device.getDeviceTypeId()||null==device.getProductId()||null==device.getGroupId()||null==device.getDeviceIndex()){
           throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                   ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String deviceKey= DeviceConstance.getDeviceKeyPrefix()+ RandomUtils.getStringRandom();
        device.setDeviceKey(deviceKey);

        device.setDeviceSecret(RandomUtils.getStringRandom());

        String token = jwtService.getToken(req, "token");
        String tenantId = jwtService.getId(token);

        device.setTenantId(tenantId);

        // 产品是租户资源边界，禁止挂载其他租户的产品。
        Product product = productMapper.selectById(device.getProductId());
        if (product == null || !StringUtils.equals(tenantId, product.getTenantId())) {
            throw new BusinessException(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(),
                    ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());
        }

        device.setActive(2);

        deviceMapper.insert(device);

        DeviceTopic deviceTopic = new DeviceTopic();
        deviceTopic.setTopic(DeviceConstance.getDeviceDataTopicPrefix()+deviceKey);
        deviceTopic.setDeviceKey(deviceKey);

        deviceTopicMapper.insert(deviceTopic);

        DeviceTopic deviceTopic1 = new DeviceTopic();
        deviceTopic1.setDeviceKey(deviceKey);
        deviceTopic1.setTopic(DeviceConstance.getDeviceCtrlTopicPrefix()+deviceKey);

        deviceTopicMapper.insert(deviceTopic1);
    }

    @Override
    public HardwareDataPageBo listDeviceHardwareData(Integer currentPage, Integer pageSize, String deviceKey,
                                                     HttpServletRequest req) {
        if (currentPage == null || pageSize == null || currentPage <= 0 || pageSize <= 0
                || StringUtils.isEmpty(deviceKey)) {
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        String tenantId = jwtService.getId(jwtService.getToken(req, "token"));
        QueryWrapper<Device> deviceQueryWrapper = new QueryWrapper<>();
        deviceQueryWrapper.eq("device_key", deviceKey).eq("tenant_id", tenantId);
        if (deviceMapper.selectCount(deviceQueryWrapper) == 0) {
            throw new BusinessException(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(),
                    ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());
        }

        long startIndex = ((long) currentPage - 1) * pageSize;
        long endIndex = startIndex + pageSize - 1;

        String listKey= RedisConstance.getHardwareDataPrefix()+deviceKey;
        Long count = redisManager.countList(listKey);

        List<String> stringList = redisManager.listRange(listKey, startIndex, endIndex);
        HardwareDataPageBo pageBo = new HardwareDataPageBo();
        pageBo.setTotal(count.intValue());
        pageBo.setContentJson(stringList);
        return pageBo;
    }
}
