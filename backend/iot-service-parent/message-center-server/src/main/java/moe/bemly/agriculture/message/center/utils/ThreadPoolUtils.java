package moe.bemly.agriculture.message.center.utils;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadPoolUtils {

    private static ThreadPoolExecutor messageRedirectTreadPoolExecutor = new ThreadPoolExecutor(
            10,
            100,
            10,
            TimeUnit.SECONDS, new ArrayBlockingQueue<>(8192)
    );

    public static ThreadPoolExecutor getMessageRedirectTreadPoolExecutor() {
        return messageRedirectTreadPoolExecutor;
    }
}
