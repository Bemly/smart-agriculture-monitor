package moe.bemly.agriculture.iotservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.pojo.DeviceTopic;
import moe.bemly.agriculture.iotservice.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.iotservice.service.DeviceTopicService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceTopicServiceImpl extends ServiceImpl<DeviceTopicMapper, DeviceTopic> implements DeviceTopicService {

    @Autowired
    private DeviceTopicMapper deviceTopicMapper;

    @Override
    public List<DeviceTopic> listByDeviceKey(String deviceKey) {
        if(StringUtils.isEmpty(deviceKey)){
            throw new BusinessException(ResponseCode.PARAMETER_EXCEPTION.getCode(),
                    ResponseCode.PARAMETER_EXCEPTION.getMessage());
        }

        QueryWrapper<DeviceTopic> deviceTopicQueryWrapper = new QueryWrapper<>();
        deviceTopicQueryWrapper.eq("device_key",deviceKey);

        List<DeviceTopic> deviceTopicList = deviceTopicMapper.selectList(deviceTopicQueryWrapper);
        return deviceTopicList;
    }
}
