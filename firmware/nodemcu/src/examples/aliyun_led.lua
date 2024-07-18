-- Sanitized NodeMCU example. Configure placeholders before flashing.
clientid="YOUR_MQTT_CLIENT_ID"
keepalive=120
username="YOUR_MQTT_USERNAME"
password="YOUR_MQTT_PASSWORD"
host="YOUR_MQTT_HOST"
port="1883"
publishtopic="/sys/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/thing/event/property/post"
subscribetopic="/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/user/get"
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

publish_message="{\"id\":1231241,\"params\":{\"TEMP\":4000},\"version\":\"1.0\",\"method\":\"thing.event.property.post\"}"


function MQTT()
    MqttCLIENT=mqtt.Client(clientid, keepalive, username, password)
    MqttCLIENT:connect(host, port,
                function(client)
                    print("Connected to MQTT Broker")
                    MqttCLIENT:publish(publishtopic, publish_message, publish_qos, 0)
                    MqttCLIENT:subscribe(subscribetopic, subscrib_qos,
                    function(client)
                        print("Subscribed to topic")
                    end)
                    MqttCLIENT:on("message",
                    function(client,topic, message)
                        print(topic.. ": ".. message)
                    end)
                end,
                function(client, reason)
                    print("Failed to connect to MQTT Broker, reason: ".. reason)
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
