package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.pojo.DeviceType;
import moe.bemly.agriculture.iotservice.mapper.DeviceTypeMapper;
import moe.bemly.agriculture.iotservice.service.DeviceTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class DeviceTypeServiceImpl extends ServiceImpl<DeviceTypeMapper, DeviceType> implements DeviceTypeService {

}
