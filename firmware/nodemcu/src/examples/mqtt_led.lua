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

wifi.setmode(wifi.STATION)
gpio.mode(4, gpio.OUTPUT)
deviceTimer = tmr.create()
SOFTUART=softuart.setup(9600, 2, 3)

function control_led(status)
    if status == 1 then
        gpio.write(4, gpio.LOW)
    elseif status == 0 then
        gpio.write(4, gpio.HIGH)
    end
end

function MQTT()
    MqttCLIENT=mqtt.Client(clientid, keepalive, username, password)
    MqttCLIENT:connect(host, port,
                function(client)
                    for i = 1, 20 do
                        print("Connected to MQTT Broker")
                        payload="{\"temp\":28}"
                        MqttCLIENT:publish(publishtopic, payload, publish_qos, 0)
                        client:subscribe(subscribetopic, subscrib_qos,
                        function(client)
                            print("Subscribed to topic")
                        end)
                        client:on("message",
                        function(client,topic, message)
                            --print(topic.. ": ".. message)
                            if message == "{\"LED\":true}" then
                                control_led(1)
                            elseif message == "{\"LED\":false}" then
                                control_led(0)
                            end
                        end
                        )
                        SOFTUART:on("data",19,
                        function(data)
                            print(data)
                            heat,light=data:match("Heat:(%d+),Ligt:(%d+)")
                            deviceTimer={}
                            deviceTimer.heat = heat
                            deviceTimer.light = light
                            ok, json = pcall(sjson.encode,deviceTimer)
                            if ok then
                                print(json)
                            else
                                print("failed to encode!")
                            end
                            MqttCLIENT:publish(publishtopic,json, publish_qos, 0)
                        end
                        )
                    end
                end,
                function(client, reason)
                    print("Failed to connect to MQTT Broker, reason: "..reason)
                end)
end


deviceTimer:register(1000, tmr.ALARM_AUTO,
function()
    if wifi.sta.getip() == nil then
         control_led(0)
         print("Waiting for IP address...")
    else
         control_led(1)
         print("IP address is ".. wifi.sta.getip())
         deviceTimer:stop()
         MQTT()
    end
end
)


station_config = {}
station_config.ssid = "YOUR_WIFI_SSID"
station_config.pwd = "YOUR_WIFI_PASSWORD"

wifi.sta.config(station_config)

wifi.sta.connect()

deviceTimer:start()
