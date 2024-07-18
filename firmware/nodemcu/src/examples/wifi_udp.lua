-- Sanitized NodeMCU example. Configure placeholders before flashing.
wifi.setmode(wifi.STATION)
gpio.mode(4, gpio.OUTPUT)
deviceTimer = tmr.create()

function control_led(status)
    if status == 1 then
        gpio.write(4, gpio.LOW)
    elseif status == 0 then
        gpio.write(4, gpio.HIGH)
    end
end

function UDP()
    UDPSocket=net.createUDPSocket()
    UDPSocket:send(8089,"YOUR_SERVER_HOST", "Hello, UDP")
    UDPSocket:on("receive",
    function(socket,data,port,ip)
        print("data is "..data)
        print("port is "..port)
        print("ip is "..ip)
        if data == "LED_ON" then
            control_led(1)
        elseif data == "LED_OFF" then
            control_led(0)
        else
            print("Unknown command")
        end
    end
    )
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
         UDP()
    end
end
)


station_config = {}
station_config.ssid = "YOUR_WIFI_SSID"
station_config.pwd = "YOUR_WIFI_PASSWORD"

wifi.sta.config(station_config)

wifi.sta.connect()

deviceTimer:start()
