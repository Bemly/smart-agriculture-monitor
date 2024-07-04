package moe.bemly.agriculture.utils;

import javax.servlet.http.HttpServletRequest;

public class IpUtils {

    public static String getIpAddress(HttpServletRequest request) {
        // 默认不信任可伪造的转发头；可信代理场景应在网关层完成地址规范化。
        String address = request.getRemoteAddr();
        return address == null || address.trim().isEmpty() ? "unknown" : address.trim();
    }

}
