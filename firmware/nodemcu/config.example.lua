return {
  wifi = {
    ssid = 'YOUR_WIFI_SSID',
    password = 'YOUR_WIFI_PASSWORD'
  },
  mqtt = {
    host = 'YOUR_MQTT_HOST',
    port = 1883,
    client_id = 'YOUR_MQTT_CLIENT_ID',
    username = 'YOUR_MQTT_USERNAME',
    password = 'YOUR_MQTT_PASSWORD',
    keepalive = 120,
    qos = 0,
    telemetry_topic = 'greenhouse/data',
    command_topic = 'greenhouse/control'
  },
  aliyun = {
    product_key = 'YOUR_PRODUCT_KEY',
    device_key = 'YOUR_DEVICE_KEY',
    telemetry_topic = '/sys/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/thing/event/property/post',
    command_topic = '/YOUR_PRODUCT_KEY/YOUR_DEVICE_KEY/user/get'
  },
  pins = {
    led = 4
  },
  uart = {
    softuart_baud = 9600,
    softuart_rx = 2,
    softuart_tx = 3
  }
}
