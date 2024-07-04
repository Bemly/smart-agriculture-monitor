package moe.bemly.agriculture.message.center.controller;

import moe.bemly.agriculture.message.center.result.Result;
import moe.bemly.agriculture.message.center.service.MessageService;
import moe.bemly.agriculture.vo.DriverMqttAuthVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/iot/messageservice")
@Slf4j
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/hardware/auth")
    public Result<DriverMqttAuthVo> auth(@RequestBody DriverMqttAuthVo driverMqttAuthVo) {
        driverMqttAuthVo=messageService.auth(driverMqttAuthVo);
        return Result.ok(driverMqttAuthVo);
    }

}
