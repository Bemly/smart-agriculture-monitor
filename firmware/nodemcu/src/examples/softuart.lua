-- Sanitized NodeMCU example. Configure placeholders before flashing.
deviceTimer = tmr.create()
SOFTUART=softuart.setup(9600, 2, 3)
SOFTUART:on("data",9,
            function(data)
                print(data)
            end
            )
deviceTimer:register(1000, tmr.ALARM_AUTO,
function()
    SOFTUART:write("Hello, world!\r\n")
end
)

deviceTimer:start()
