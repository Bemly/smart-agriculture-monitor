package moe.bemly.agriculture.iotservice.interceptor;

import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.exception.BusinessException;
import moe.bemly.agriculture.iotservice.status.slot.base.SlotChain;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class GlobalInterceptor implements HandlerInterceptor {

    @Autowired
    private SlotChain slotChain;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        try {
            slotChain.dealReq(request);
            return true;
        }catch (Exception err){
            log.error("请求前置处理失败, path={}", request.getRequestURI(), err);
            R error=null;
            if(err instanceof BusinessException){
                BusinessException businessException= (BusinessException) err;
                 error = R.error(businessException.getCode(), businessException.getMessage());

            }else{

                error = R.error(ResponseCode.SYSTEM_EXCEPTION.getCode(), ResponseCode.SYSTEM_EXCEPTION.getMessage());
            }

            HttpResponseUtils.sendResponse(response,error);
            return false;
        }
    }
}
