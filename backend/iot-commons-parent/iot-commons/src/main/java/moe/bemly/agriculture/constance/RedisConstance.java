package moe.bemly.agriculture.constance;

public class RedisConstance {

    private static final String BLACK_PREFIX = "black:";

    private static final String LIMIT_PREFIX = "limit:";

    private static final String HEART_BEAT = "heart:beat";

    private static final String HARDWARE_DATA_PREFIX = "hardware:data:";

    private static final String DEVICE_SEND_COMMAND_PREFIX = "device:send:command:";

    public static String getDeviceSendCommandPrefix() {
        return DEVICE_SEND_COMMAND_PREFIX;
    }

    private static final Integer HARDWARE_DATA_COUNT = 10000;

    public static Integer getHardwareDataCount() {
        return HARDWARE_DATA_COUNT;
    }

    public static String getHardwareDataPrefix() {
        return HARDWARE_DATA_PREFIX;
    }

    public static String getHeartBeat() {
        return HEART_BEAT;
    }

    private static final Integer LIMIT_MINUTE_COUNT = 300;

    private static final Integer LIMIT_HOUR_COUNT = 500;

    private static final Integer LIMIT_DAY_COUNT = 3000;

    public static Integer getLimitDayCount() {
        return LIMIT_DAY_COUNT;
    }

    public static Integer getLimitHourCount() {
        return LIMIT_HOUR_COUNT;
    }

    public static Integer getLimitMinuteCount() {
        return LIMIT_MINUTE_COUNT;
    }

    public static String getLimitPrefix() {
        return LIMIT_PREFIX;
    }

    public static String getBlackPrefix() {
        return BLACK_PREFIX;
    }
}
