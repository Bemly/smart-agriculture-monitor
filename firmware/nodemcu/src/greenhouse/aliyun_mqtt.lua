-- Sanitized NodeMCU example. Configure placeholders before flashing.
SUART=softuart.setup(9600, 2, 3)

mqttHostUrl="YOUR_MQTT_HOST"
clientId="YOUR_MQTT_CLIENT_ID"
username="YOUR_MQTT_USERNAME"
passwd="YOUR_MQTT_PASSWORD"
pubtopic="/sys/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/thing/event/property/post"
subtopic="/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/user/get"

local ledPin = 4
gpio.mode(ledPin, gpio.OUTPUT)

wifi.setmode(wifi.STATION)
local qftimer = tmr.create()
station_cfg={}
station_cfg.ssid="YOUR_WIFI_SSID"
station_cfg.pwd="YOUR_WIFI_PASSWORD"
station_cfg.save=false

function controlLED(state)
    if state == 0 then
        gpio.write(ledPin, gpio.LOW) -- 灯亮
    elseif state == 1 then
        gpio.write(ledPin, gpio.HIGH) -- 灯熄
    else
        print("Invalid state.")
    end
end
controlLED(1)

function MQTT()
    MQTT_Client =mqtt.Client(clientId, 120,username,passwd)
    MQTT_Client:connect(mqttHostUrl,1883, false,
    function(client)
        t1= {temp1="123"}
        ok, json = pcall(sjson.encode,t1)
        print(json)
        --json="{\"id\":1711002746931,\"params\":{\"temp\":60},\"version\":\"1.0\",\"method\":\"thing.event.property.post\"}"
        client:publish(pubtopic,json, 0, 0)
        client:subscribe(subtopic,0)
        SUART:on("data","}",
        function(data)
           -- t1= {temp1="123"}
            --ok, json = pcall(sjson.encode,t1)
         print(data)
         client:publish(pubtopic,data, 0, 0)
        end
        )
    end)
    MQTT_Client:on("message",
    function(RCV_client, RCV_topic, RCV_message)
        print(RCV_message)
        --{"method":"thing.service.property.set","id":"1040008838","params":{"temp":20},"version":"1.0.0"}
        t=sjson.decode(RCV_message)
        print(t.method)
        --print(t.id)
        --print(t.params)
        --print(t.version)
        --print(t.params.temp)
        if t.LED==true then
        controlLED(0)
        SUART:write("control:led:on\r\n")
        elseif t.LED==false then
        controlLED(1)
        SUART:write("control:led:off\r\n")
        end
        if t.pump==true then
            controlLED(0)
            SUART:write("control:pump:on\r\n")
            elseif t.pump==false then
            controlLED(1)
            SUART:write("control:pump:off\r\n")
        end
    end)
end

wifi.sta.config(station_cfg)

qftimer:register(1000,tmr.ALARM_AUTO,
function()
    if wifi.sta.getip() == nil then
        print("正在连接……")
    else
        print("连接成功，IP是"..wifi.sta.getip())
        qftimer:stop()
        controlLED(0)
        MQTT()
    end
end
)

wifi.sta.connect()
qftimer:start()
