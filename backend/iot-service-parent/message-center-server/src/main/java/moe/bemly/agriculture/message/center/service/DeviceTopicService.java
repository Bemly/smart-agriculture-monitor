package moe.bemly.agriculture.message.center.service;

import com.baomidou.mybatisplus.extension.service.IService;
import moe.bemly.agriculture.pojo.DeviceTopic;

import java.util.List;

public interface DeviceTopicService extends IService<DeviceTopic> {

    List<DeviceTopic> getAllDeviceTopics();
}
