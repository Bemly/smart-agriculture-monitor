package moe.bemly.agriculture.iotservice.service;

import moe.bemly.agriculture.vo.DeviceVo;
import moe.bemly.agriculture.vo.TwinSnapshotVo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface DigitalTwinService {

    List<DeviceVo> listDevices(HttpServletRequest request);

    TwinSnapshotVo latest(String deviceKey, HttpServletRequest request);
}
