package moe.bemly.agriculture.message.center.service;

import com.baomidou.mybatisplus.extension.service.IService;
import moe.bemly.agriculture.pojo.Device;
import moe.bemly.agriculture.vo.CmdParamVo;

public interface DeviceService extends IService<Device> {

    void sendCommand(CmdParamVo cmdParamVo);
}
