package moe.bemly.agriculture.constance;

public class DeviceConstance {

    private static final String DEVICE_KEY_PREFIX = "device_";

    private static final String DEVICE_DATA_TOPIC_PREFIX = "/qfjava/device/data/";

    private static final String DEVICE_CTRL_TOPIC_PREFIX = "/qfjava/device/ctrl/";

    public static String getDeviceCtrlTopicPrefix() {
        return DEVICE_CTRL_TOPIC_PREFIX;
    }

    public static String getDeviceDataTopicPrefix() {
        return DEVICE_DATA_TOPIC_PREFIX;
    }

    public static String getDeviceKeyPrefix() {
        return DEVICE_KEY_PREFIX;
    }
}
