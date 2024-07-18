-- Sanitized NodeMCU example. Configure placeholders before flashing.
gpio.mode(4, gpio.OUTPUT)
deviceTimer = tmr.create()
local ledstate=0


function control_led(status)
    if status == 1 then
        gpio.write(4, gpio.LOW)
    elseif status == 0 then
        gpio.write(4, gpio.HIGH)
    end
end


deviceTimer:register(1000, tmr.ALARM_AUTO,
function()
    control_led(ledstate)
    ledstate=1-ledstate
end
)

deviceTimer:start()
