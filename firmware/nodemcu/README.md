# NodeMCU 固件示例

本目录保存从原项目导入并脱敏的 NodeMCU / ESP8266 Lua 源码。所有 WiFi、MQTT、阿里云凭据和写死 IP 均已替换为占位符。

## 目录结构

```text
firmware/nodemcu/
├── config.example.lua
├── MQTT_PROTOCOL.md
├── SOURCES.md
└── src/
    ├── greenhouse/
    │   ├── local_mqtt.lua
    │   └── aliyun_mqtt.lua
    ├── examples/
    │   ├── aliyun_led.lua
    │   ├── gpio.lua
    │   ├── match.lua
    │   ├── mqtt_led.lua
    │   ├── print.lua
    │   ├── sjson.lua
    │   ├── softuart.lua
    │   ├── tcp.lua
    │   ├── tcp_uart.lua
    │   ├── timer.lua
    │   └── wifi_udp.lua
    └── exercises/
        ├── sortusatr.lua
        └── test_uart.lua
```

## 刷写前准备

1. 使用带 `mqtt`、`gpio`、`tmr`、`wifi`、`net`、`softuart`、`sjson`、`uart` 模块的 NodeMCU 固件。
2. 用 ESPlorer 或 NodeMCU PyFlasher 上传脚本。
3. 将脚本顶部的 `YOUR_*` 占位符替换为本机配置，或参考 `config.example.lua` 建立自己的配置模块。
4. 核对 GPIO 和软串口引脚。示例默认 LED 使用 GPIO 4，软串口使用 RX 2、TX 3。
5. 先在本地 MQTT Broker 测试，再连接真实设备。

## 主要入口

- `src/greenhouse/local_mqtt.lua`：本地 MQTT、传感器 JSON 上报、水泵/灯光/风扇控制。
- `src/greenhouse/aliyun_mqtt.lua`：阿里云 MQTT 属性上报、LED 和水泵控制。
- `src/examples/mqtt_led.lua`：课堂版 MQTT LED 控制与串口数据转发。
- `src/examples/aliyun_led.lua`：阿里云属性上报示例。
- `src/examples/tcp.lua`、`tcp_uart.lua`、`wifi_udp.lua`：TCP/UDP 与软串口练习。

## 安全说明

- 不要把真实密码、Token、设备密钥或生产环境配置提交到 Git。
- 示例中的主题名不含真实产品信息；接入阿里云时需替换为实际产品和设备标识。
- 原脚本中的固定位置 JSON 解析较脆弱，建议后续改为 `sjson.decode` 按字段解析。
- 控制命令请配合服务端鉴权和设备侧白名单，不要直接暴露匿名 MQTT 控制主题。

## 未导入内容

NAS 归档中的固件二进制、PDF、EXE、JDK 和 EMQX 安装包未纳入仓库，只保留 Lua 源码与协议文档。
