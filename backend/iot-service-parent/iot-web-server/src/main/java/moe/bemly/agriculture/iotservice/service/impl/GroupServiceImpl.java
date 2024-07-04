package moe.bemly.agriculture.iotservice.service.impl;

import moe.bemly.agriculture.pojo.Group;
import moe.bemly.agriculture.iotservice.mapper.GroupMapper;
import moe.bemly.agriculture.iotservice.service.GroupService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class GroupServiceImpl extends ServiceImpl<GroupMapper, Group> implements GroupService {

}
