package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.pojo.DeviceModel;
import moe.bemly.agriculture.iotservice.mapper.DeviceModelMapper;
import moe.bemly.agriculture.iotservice.service.DeviceModelService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class DeviceModelServiceImpl extends ServiceImpl<DeviceModelMapper, DeviceModel> implements DeviceModelService {

}
