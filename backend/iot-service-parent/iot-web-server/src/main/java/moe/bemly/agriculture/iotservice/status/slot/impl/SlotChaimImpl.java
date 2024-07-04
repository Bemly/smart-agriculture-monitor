package moe.bemly.agriculture.iotservice.status.slot.impl;

import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.status.slot.base.BaseSlot;
import moe.bemly.agriculture.iotservice.status.slot.base.SlotChain;
import moe.bemly.agriculture.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@Component
public class SlotChaimImpl implements SlotChain {

    @Autowired
    private Map<String, BaseSlot> baseSlotMap;

    @Value("${slot.order}")
    private String slotOrder;

    @Override
    public void dealReq(HttpServletRequest req) {
        if (null == baseSlotMap) {
            throw new BusinessException(ResponseCode.BASE_SLOT_EXCEPTION.getCode()
                    , ResponseCode.BASE_SLOT_EXCEPTION.getMessage());
        }

        if (StringUtils.isEmpty(slotOrder)) {
            throw new BusinessException(ResponseCode.BASE_SLOT_ORDER_EXCEPTION.getCode()
                    , ResponseCode.BASE_SLOT_ORDER_EXCEPTION.getMessage());
        }

        String[] split = slotOrder.split(",");
        for (int i = 0; i < split.length; i++) {
            String order = split[i];

            if (!StringUtils.isEmpty(order)) {

                BaseSlot baseSlot = baseSlotMap.get(order);
                if (null == baseSlot) {

                    throw new BusinessException(ResponseCode.BASE_SLOT_NAME_EXCEPTION.getCode(), ResponseCode.BASE_SLOT_NAME_EXCEPTION.getMessage());
                }

                baseSlot.dealReq(req);
            }
        }

    }
}
