-- Sanitized NodeMCU example. Configure placeholders before flashing.

SOFTUART=softuart.setup(115200, 2, 3)
SOFTUART:on("data",42,
            function(data)
                print(data)
            end
            )

SOFTUART:write("  zLED_OFF\r\n")
