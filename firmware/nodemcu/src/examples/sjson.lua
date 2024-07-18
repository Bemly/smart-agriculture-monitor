-- Sanitized NodeMCU example. Configure placeholders before flashing.
deviceTimer={}
deviceTimer.temp = 25
deviceTimer.humidity = 50

json =sjson.encode(deviceTimer)
print(json)
