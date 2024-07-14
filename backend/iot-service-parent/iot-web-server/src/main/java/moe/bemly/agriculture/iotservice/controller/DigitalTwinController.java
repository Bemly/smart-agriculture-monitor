package moe.bemly.agriculture.iotservice.controller;

import moe.bemly.agriculture.iotservice.service.DigitalTwinService;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.vo.DeviceVo;
import moe.bemly.agriculture.vo.TwinSnapshotVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/iotservice/twin")
@Api(tags = "数字孪生", description = "数字孪生只读数据接口")
public class DigitalTwinController {

    @Resource
    private DigitalTwinService digitalTwinService;

    @GetMapping("/devices")
    @PreAuthorize("hasAnyRole('ROLE_admin', 'ROLE_operator', 'ROLE_TENANT')")
    @ApiOperation("查询当前账号可见设备")
    public R devices(HttpServletRequest request) {
        List<DeviceVo> devices = digitalTwinService.listDevices(request);
        return R.ok().data("deviceList", devices);
    }

    @GetMapping("/devices/{deviceKey}/latest")
    @PreAuthorize("hasAnyRole('ROLE_admin', 'ROLE_operator', 'ROLE_TENANT')")
    @ApiOperation("查询设备最新遥测快照")
    public R latest(@PathVariable("deviceKey") String deviceKey, HttpServletRequest request) {
        TwinSnapshotVo snapshot = digitalTwinService.latest(deviceKey, request);
        return R.ok().data("snapshot", snapshot);
    }
}
