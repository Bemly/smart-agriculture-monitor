package moe.bemly.agriculture.iotservice.controller;

import moe.bemly.agriculture.bo.HardwareDataPageBo;
import moe.bemly.agriculture.iotservice.service.DeviceService;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.result.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/iotservice/device")
@Api(description = "设备模块",tags = "设备模块")
public class DeviceController {

    @Resource
    private DeviceService deviceService;

    @PostMapping("/api/addDevice")
    @Secured("ROLE_TENANT")
    @ApiOperation("添加设备")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R addDevice(@RequestBody Device device, HttpServletRequest req){
        deviceService.addDevice(device,req);
        return R.ok();
    }

    @GetMapping("/listDeviceHardwareData/{currentPage}/{pageSize}/{deviceKey}")
    @Secured("ROLE_TENANT")
    @ApiOperation("查询设备数据")
    @ApiImplicitParam(name = "token",value = "用户令牌",required = true,dataType = "string",paramType = "header")
    public R listDeviceHardwareData(@PathVariable("currentPage") Integer currentPage,@PathVariable("pageSize") Integer pageSize,@PathVariable("deviceKey") String deviceKey,HttpServletRequest req){
        HardwareDataPageBo pageBo=deviceService.listDeviceHardwareData(currentPage,pageSize,deviceKey,req);
        return R.ok().data("total",pageBo.getTotal()).data("data",pageBo.getContentJson());
    }
}
