package moe.bemly.agriculture.iotservice.controller;

import moe.bemly.agriculture.iotservice.mapper.DeviceTopicMapper;
import moe.bemly.agriculture.iotservice.service.DeviceTopicService;
import moe.bemly.agriculture.pojo.DeviceTopic;
import moe.bemly.agriculture.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/iotservice/device-topic")
@Api(tags = "设备的topic模块",description = "设备的topic模块")
public class DeviceTopicController {

    @Autowired
    private DeviceTopicService deviceTopicService;

    @GetMapping("listByDeviceKey")
    @ApiOperation("通过设备key查询设备具有的topic列表")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R listByDeviceKey(String deviceKey){
       List<DeviceTopic> deviceTopicList= deviceTopicService.listByDeviceKey(deviceKey);
       return R.ok().data("deviceTopicList",deviceTopicList);
    }

}
