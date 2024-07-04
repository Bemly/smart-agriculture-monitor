package moe.bemly.agriculture.greenhourse.controller;

import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.CmdParamVo;
import moe.bemly.agriculture.vo.DriverMqttAuthVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/greenhouse/device")
@Api(tags = "设备模块",description = "设备模块")
public class DeviceControll {

    @PostMapping("/sendCommand")
    @PreAuthorize("isAuthenticated()")
    public R sendCommand(@RequestBody CmdParamVo cmdParamVo){

        return R.ok();
    }

}
