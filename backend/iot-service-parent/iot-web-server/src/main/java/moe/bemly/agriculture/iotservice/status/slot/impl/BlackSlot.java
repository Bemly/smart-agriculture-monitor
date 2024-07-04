package moe.bemly.agriculture.iotservice.status.slot.impl;

import moe.bemly.agriculture.constance.RedisConstance;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.status.slot.base.BaseSlot;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.utils.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

@Component
@Slf4j
public class BlackSlot implements BaseSlot {

    @Autowired
    private RedisManager redisManager;

    @Override
    public void dealReq(HttpServletRequest req) {
       log.info("黑名单链条执行....");

        String ipAddress = IpUtils.getIpAddress(req);

        String key= RedisConstance.getBlackPrefix()+ipAddress;

        boolean tag=redisManager.hasKey(key);
        if(tag){

            throw new BusinessException(ResponseCode.BLACK_EXCEPTION.getCode(),
                    ResponseCode.BLACK_EXCEPTION.getMessage());
        }

        log.info("黑名单校验通过....");
    }
}
