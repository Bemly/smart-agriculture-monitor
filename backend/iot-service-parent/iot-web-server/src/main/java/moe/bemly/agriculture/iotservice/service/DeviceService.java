package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.bo.HardwareDataPageBo;
import moe.bemly.agriculture.pojo.Device;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;

public interface DeviceService extends IService<Device> {

    void addDevice(Device device,HttpServletRequest req);

    HardwareDataPageBo listDeviceHardwareData(Integer currentPage, Integer pageSize, String deviceKey,
                                               HttpServletRequest req);
}
