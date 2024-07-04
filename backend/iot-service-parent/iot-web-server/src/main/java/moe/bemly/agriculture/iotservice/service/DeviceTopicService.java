package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.pojo.DeviceTopic;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface DeviceTopicService extends IService<DeviceTopic> {

    List<DeviceTopic> listByDeviceKey(String deviceKey);
}
