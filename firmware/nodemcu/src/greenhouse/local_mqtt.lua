-- Sanitized NodeMCU example. Configure placeholders before flashing.
clientid="YOUR_MQTT_CLIENT_ID"
keepalive=120
username="YOUR_MQTT_USERNAME"
password="YOUR_MQTT_PASSWORD"
host="YOUR_MQTT_HOST"
port="1883"
publishtopic="greenhouse/data"
subscribetopic="greenhouse/control"
publish_qos = 0
subscrib_qos = 0

-- 传感器
-- -- 温度 空气湿度 土壤湿度 光照 PH值 相机
-- 控制器
-- -- 水泵 灯光 风扇 舵机

push_packet = {} -- 推 过去
push_packet.id = 1
push_packet.pump = 0
push_packet.light = 0
push_packet.fan = 0
push_packet.servo = 0
push_packet.temp = 0
push_packet.airhum = 0
push_packet.soilhum = 0
push_packet.brightness = 0
push_packet.ph = 0
push_packet.buffer = 0

--[[
pull_packet = {} -- 拉 过来
pull_packet.pump = 0
pull_packet.light = 0
pull_packet.fan = 0
pull_packet.servo = 0
]]

wifi.setmode(wifi.STATION)
gpio.mode(4, gpio.OUTPUT)
Process = tmr.create()


SOFTUART=softuart.setup(115200, 2, 3)
SOFTUART:on("data",42, function(data)
    print(data)
    --不是json就给爷丢了
    if data:sub(1, 1) == "{" and data:sub(-1) == "}" then
        push_packet.temp = tonumber(data:sub(9,10))
        push_packet.soilhum = tonumber(data:sub(18,19))
        push_packet.airhum = tonumber(data:sub(27,30))
        push_packet.brightness = tonumber(data:sub(38,41))
    end
end)

function MQTT()
    MqttCLIENT = mqtt.Client(clientid, keepalive, username, password)
    MqttCLIENT:connect(host, port,
        function(client)
            print("Connected to MQTT Broker")
            client:subscribe(subscribetopic, subscrib_qos,
                function(client)
                    print("Subscribed to topic")
                end
            )

            -- 设置定时器，每隔2秒发送一次数据
            tmr.create():alarm(2000, tmr.ALARM_AUTO, function()
                ok, payload = pcall(sjson.encode, push_packet)
                if ok then
                    client:publish(publishtopic, payload, publish_qos, 0)
                else
                    print("Failed to encode push_packet")
                end
            end)

            -- 监听消息
            client:on("message",
                function(client, topic, message)
                    pull_packet = sjson.decode(message)
                    if pull_packet.id ~= 1 then
                        print("Get data.")
                        if pull_packet.light == 0 then SOFTUART:write("  zLED_OFF\r\n")
                        elseif pull_packet.light == 1 then SOFTUART:write("  zLED_ON\r\n")
                        end
                        tmr.delay(100)
                        if pull_packet.pump == 0 then SOFTUART:write("  zPump_OFF\r\n")
                        elseif pull_packet.pump == 1 then SOFTUART:write("  zPump_ON\r\n")
                        end
                        tmr.delay(100)
                        if pull_packet.fan == 0 then SOFTUART:write("  zFan_OFF\r\n")
                        elseif pull_packet.fan == 1 then SOFTUART:write("  zFan_ON\r\n")
                        end
                        --[[
                        tmr.delay(100)
                        if pull_packet.servo == 0 then SOFTUART:write("  zLED_OFF\r\n")
                        elseif pull_packet.servo == 1 then SOFTUART:write("  zLED_ON\r\n")
                        end
                        ]]

                        push_packet.light = pull_packet.light
                        push_packet.pump = pull_packet.pump
                        push_packet.fan = pull_packet.fan
                        push_packet.servo = pull_packet.servo
                    end
                end
            )
        end,
        function(client, reason)
            print("Failed to connect to MQTT Broker, reason: "..reason)
        end
    )
end

Process:register(1000, tmr.ALARM_AUTO,
function()
    if wifi.sta.getip() == nil then
         print("Waiting for IP address...")
    else
         print("IP address is ".. wifi.sta.getip())
         Process:stop()
         MQTT()
    end
end
)

station_config = {}
station_config.ssid = "YOUR_WIFI_SSID"
station_config.pwd = "YOUR_WIFI_PASSWORD"

wifi.sta.config(station_config)
wifi.sta.connect()

Process:start()
