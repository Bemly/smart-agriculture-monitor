package moe.bemly.agriculture.message.center.service.impl;

import moe.bemly.agriculture.message.center.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.message.center.service.DeviceTopicService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import moe.bemly.agriculture.pojo.DeviceTopic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class DeviceTopicServiceImpl extends ServiceImpl<DeviceTopicMapper, DeviceTopic> implements DeviceTopicService {

    @Autowired
    private DeviceTopicMapper deviceTopicMapper;

    public List<DeviceTopic> getAllDeviceTopics() {
        return deviceTopicMapper.selectList(null);
    }
}
