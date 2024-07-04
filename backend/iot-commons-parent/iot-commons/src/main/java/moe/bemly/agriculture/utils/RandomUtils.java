package moe.bemly.agriculture.utils;

import java.util.UUID;

public class RandomUtils {

    public static synchronized String getStringRandom() {
       return UUID.randomUUID().toString().replace("-","");
    }
}
