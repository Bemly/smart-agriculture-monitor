import request from './request';

export function listTwinDevices() {
  return request.get('/iotservice/twin/devices');
}

export function getTwinSnapshot(deviceKey) {
  return request.get(`/iotservice/twin/devices/${encodeURIComponent(deviceKey)}/latest`);
}

export function sendTwinCommand(deviceKey, value) {
  return request.post('/device/api/sendCommand', {
    deviceKey,
    deviceSubCode: 0,
    cmdName: 'on_off',
    value: String(value)
  });
}
