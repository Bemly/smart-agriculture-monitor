package moe.bemly.agriculture.status.slot.impl;

import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.status.slot.base.BaseSlot;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.utils.IpUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class LimitSlot implements BaseSlot {

    @Resource
    private RedisManager redisManager;

    @Override
    public void dealReq(HttpServletRequest req) {
        String ipAddress = IpUtils.getIpAddress(req);
        String key = RedisConstance.getLimitPrefix() + ipAddress;
        List<Long> result = redisManager.recordRateLimit(key, 60_000L, 3_600_000L, 86_400_000L,
                RedisConstance.getLimitMinuteCount(), RedisConstance.getLimitHourCount(),
                RedisConstance.getLimitDayCount(), java.util.UUID.randomUUID().toString());

        if (result != null && result.get(0) < 0) {
            redisManager.setIfAbsent(RedisConstance.getBlackPrefix() + ipAddress, "1", 1, TimeUnit.DAYS);
            int window = result.get(1).intValue();
            ResponseCode code = window == 1 ? ResponseCode.LIMIT_MINUTE_EXCEPTION
                    : window == 2 ? ResponseCode.LIMIT_HOUR_EXCEPTION : ResponseCode.LIMIT_DAY_EXCEPTION;
            throw new BusinessException(code.getCode(), code.getMessage());
        }
    }
}
