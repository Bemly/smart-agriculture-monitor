package moe.bemly.agriculture.message.center.service.impl;

import moe.bemly.agriculture.message.center.pojo.MqttUser;
import moe.bemly.agriculture.message.center.mapper.MqttUserMapper;
import moe.bemly.agriculture.message.center.service.MqttUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class MqttUserServiceImpl extends ServiceImpl<MqttUserMapper, MqttUser> implements MqttUserService {

}
