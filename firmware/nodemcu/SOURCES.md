# 源码来源与去重记录

| 导入文件 | 原始来源 | 说明 |
| --- | --- | --- |
| `src/greenhouse/local_mqtt.lua` | `Public/MQTT.lua` | 本地 MQTT 温室主脚本 |
| `src/greenhouse/local_mqtt.lua` | `Public/init.lua` | 与 `Public/MQTT.lua` 内容相同，未重复导入 |
| `src/greenhouse/aliyun_mqtt.lua` | `Public/智慧农业/init.lua` | 与 `practice/智慧农业.zip` 内同名文件相同 |
| `src/examples/mqtt_led.lua` | `Public/practice/WIFI/MQTT.lua` | MQTT LED 与串口转发 |
| `src/examples/aliyun_led.lua` | `Public/practice/WIFI/ALI.lua` | 阿里云属性上报 |
| `src/examples/wifi_udp.lua` | `Public/practice/WIFI/wifi.lua` | UDP 控制练习 |
| `src/examples/gpio.lua` | `Public/practice/WIFI/GPIO.lua` | GPIO 基础练习 |
| `src/examples/timer.lua` | `Public/practice/WIFI/TMR.lua` | 定时器练习 |
| `src/examples/sjson.lua` | `Public/practice/WIFI/SJSON.lua` | JSON 编码练习 |
| `src/examples/softuart.lua` | `Public/practice/WIFI/SOFTUART.lua` | 软串口练习 |
| `src/examples/tcp.lua` | `Public/practice/WIFI/TCP.lua` | TCP 控制练习 |
| `src/examples/tcp_uart.lua` | `Public/practice/WIFI/TCP_TRA.lua` | TCP 与软串口转发 |
| `src/examples/match.lua` | `Public/practice/WIFI/match.lua` | Lua 模式匹配练习 |
| `src/examples/print.lua` | `Public/practice/WIFI/print.lua` | Lua 函数练习 |
| `src/exercises/sortusatr.lua` | `Public/sortusatr.lua` | 冒泡排序练习 |
| `src/exercises/test_uart.lua` | `Public/testUART.lua` | UART 接收练习 |

所有导入文件均执行了以下脱敏：

- WiFi SSID 与密码替换为 `YOUR_WIFI_*`
- MQTT 地址、账号、密码、Client ID 替换为 `YOUR_MQTT_*`
- 阿里云产品Key、设备Key、账号和密码替换为占位符
- 写死 IP 替换为 `YOUR_SERVER_HOST`
- 原始课程标识变量统一改为通用名称
