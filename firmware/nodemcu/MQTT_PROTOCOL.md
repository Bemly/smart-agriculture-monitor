# MQTT 主题与 JSON 协议

本文档说明导入脚本实际使用的主题、报文和控制字段。所有主题均可修改，示例值不包含真实产品信息。

## 1. 本地 MQTT：温室数据与控制

适用脚本：

- `src/greenhouse/local_mqtt.lua`
- `src/examples/mqtt_led.lua`

| 方向 | 默认主题 | QoS | 周期 |
| --- | --- | --- | --- |
| 设备上报 | `greenhouse/data` | 0 | 2 秒 |
| 平台下发 | `greenhouse/control` | 0 | 按事件 |

### 温室上行 JSON

```json
{
  "id": 1,
  "pump": 0,
  "light": 0,
  "fan": 0,
  "servo": 0,
  "temp": 0,
  "airhum": 0,
  "soilhum": 0,
  "brightness": 0,
  "ph": 0,
  "buffer": 0
}
```

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `id` | number | 设备或数据包标识 |
| `pump` | number | 水泵状态，`0` 关、`1` 开 |
| `light` | number | 灯光状态，`0` 关、`1` 开 |
| `fan` | number | 风扇状态，`0` 关、`1` 开 |
| `servo` | number | 舵机状态，`0` 关、`1` 开 |
| `temp` | number | 温度 |
| `airhum` | number | 空气湿度 |
| `soilhum` | number | 土壤湿度 |
| `brightness` | number | 光照强度 |
| `ph` | number | pH 值 |
| `buffer` | number | 保留字段 |

### 温室下行 JSON

```json
{
  "id": 2,
  "pump": 1,
  "light": 0,
  "fan": 1,
  "servo": 0
}
```

脚本会把控制状态转发给 STM32 软串口：

- `zPump_ON` / `zPump_OFF`
- `zLED_ON` / `zLED_OFF`
- `zFan_ON` / `zFan_OFF`

注意：原脚本保留 `if pull_packet.id ~= 1` 判断，因此 `id = 1` 的下行包会被忽略。接入时请统一命令 ID 规则，或修改该判断。

### 基础练习 LED 报文

`src/examples/mqtt_led.lua` 使用相同主题，但下行匹配固定字符串：

```json
{"LED":true}
```

```json
{"LED":false}
```

上行可能是固定温度：

```json
{"temp":28}
```

也可能是软串口 `Heat:3542,Ligt:1999` 解析后的：

```json
{"heat":3542,"light":1999}
```

## 2. 阿里云 MQTT

适用脚本：

- `src/greenhouse/aliyun_mqtt.lua`
- `src/examples/aliyun_led.lua`

| 方向 | 主题模板 |
| --- | --- |
| 属性上报 | `/sys/{productKey}/{deviceKey}/thing/event/property/post` |
| 平台下发 | `/{productKey}/{deviceKey}/user/get` |

### 标准属性上行

```json
{
  "id": "1231241",
  "params": {
    "TEMP": 4000
  },
  "version": "1.0",
  "method": "thing.event.property.post"
}
```

`src/greenhouse/aliyun_mqtt.lua` 也可以把软串口收到的完整 JSON 原样发布到属性上报主题。

### 脚本实际支持的下行控制

当前导入脚本读取根级布尔字段：

```json
{
  "LED": true,
  "pump": false
}
```

- `LED`：切换 GPIO 4，并发送 `control:led:on/off`
- `pump`：发送 `control:pump:on/off`

阿里云标准服务调用通常使用 `method` + `params` 结构；如果平台只发送标准结构，需要补充：

```json
{
  "method": "thing.service.property.set",
  "id": "1040008838",
  "params": {
    "LED": true,
    "pump": false
  },
  "version": "1.0.0"
}
```

导入脚本尚未解析该标准 `params` 结构，接入前需要增加对应分支。

## 3. TCP / UDP 辅助控制

适用脚本：

- `src/examples/tcp.lua`
- `src/examples/tcp_uart.lua`
- `src/examples/wifi_udp.lua`

| 协议 | 默认端口 | 命令 |
| --- | --- | --- |
| TCP | 8089 | `LED_ON` / `LED_OFF` |
| UDP | 8089 | `LED_ON` / `LED_OFF` |

服务器地址已替换为 `YOUR_SERVER_HOST`。`tcp_uart.lua` 会把软串口数据转发到 TCP 服务端。

## 4. 推荐的新项目协议

如果与当前智慧农业平台继续集成，建议统一为以下主题：

| 方向 | 主题 |
| --- | --- |
| 遥测 | `greenhouse/{deviceKey}/telemetry` |
| 控制 | `greenhouse/{deviceKey}/command` |
| 状态 | `greenhouse/{deviceKey}/state` |

### 推荐遥测

```json
{
  "deviceKey": "device_001",
  "timestamp": 1795990000000,
  "metrics": {
    "air_temperature": 24.5,
    "air_humidity": 61,
    "soil_humidity": 48,
    "illumination": 32000,
    "co2": 680
  },
  "controls": {
    "pump": false,
    "light": true,
    "fan": false,
    "roof_open": true
  }
}
```

### 推荐控制

```json
{
  "commandId": "cmd_001",
  "deviceKey": "device_001",
  "target": "roof",
  "value": true,
  "timestamp": 1795990001000
}
```

### 推荐状态回传

```json
{
  "commandId": "cmd_001",
  "deviceKey": "device_001",
  "target": "roof",
  "value": true,
  "status": "completed",
  "timestamp": 1795990003000
}
```

新协议建议使用 QoS 1、`retain = false`，并在服务端校验设备归属和控制权限。
