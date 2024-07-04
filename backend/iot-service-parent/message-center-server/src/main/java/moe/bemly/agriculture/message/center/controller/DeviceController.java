package moe.bemly.agriculture.message.center.controller;

import moe.bemly.agriculture.message.center.service.DeviceService;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.CmdParamVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping("/api/sendCommand")
    @PreAuthorize("isAuthenticated()")
    public R sendCommand(@RequestBody CmdParamVo cmdParamVo){
        deviceService.sendCommand(cmdParamVo);
        return R.ok();
    }

}
