-- Sanitized NodeMCU example. Configure placeholders before flashing.
wifi.setmode(wifi.STATION)

Process = tmr.create()

function Next()
    uart.setup(0, 115200, 8, uart.PARITY_NONE, uart.STOPBITS_1)
    -- when 4 chars is received.
    uart.on("data", function(data)
        print("receive from uart:", data)
        if data=="quit" then
        uart.on("data") -- unregister callback function
        end
    end, 1)
end

Process:register(1000, tmr.ALARM_AUTO,
function()
    if wifi.sta.getip() == nil then
         print("Waiting for IP address...")
    else
         print("IP address is ".. wifi.sta.getip())
         Process:stop()
         Next()
    end
end
)

station_config = {}
station_config.ssid = "YOUR_WIFI_SSID"
station_config.pwd = "YOUR_WIFI_PASSWORD"

wifi.sta.config(station_config)
wifi.sta.connect()

Process:start()
