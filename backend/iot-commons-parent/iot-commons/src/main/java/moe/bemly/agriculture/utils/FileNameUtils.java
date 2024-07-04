package moe.bemly.agriculture.utils;

import java.util.UUID;

public class FileNameUtils {

    public static synchronized String createFileName(String stuff) {
        return UUID.randomUUID().toString().replace("-", "")+stuff;
    }

}
