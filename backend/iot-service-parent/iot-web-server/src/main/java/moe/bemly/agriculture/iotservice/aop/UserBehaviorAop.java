package moe.bemly.agriculture.iotservice.aop;

import moe.bemly.agriculture.iotservice.annotation.BehaviorRecord;
import moe.bemly.agriculture.iotservice.mapper.BehaviorMapper;
import moe.bemly.agriculture.pojo.Behavior;
import moe.bemly.agriculture.utils.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@Aspect
@Component
public class UserBehaviorAop {

    @Resource
    private IJwtService jwtService;

    @Resource
    private BehaviorMapper behaviorMapper;

    private static final ThreadLocal<String> th=new ThreadLocal<>();

    private static final String pt="execution(* moe.bemly.agriculture.iotservice.controller.*.*(..))&&@annotation(behaviorRecord)";

    @Around(value = pt)
    public Object around(ProceedingJoinPoint proceedingJoinPoint, BehaviorRecord behaviorRecord) throws Throwable {
        Behavior behavior = insertAndGet(behaviorRecord);

        Object[] args = proceedingJoinPoint.getArgs();

        Object proceed = proceedingJoinPoint.proceed();
        updateSuccessStatus(behavior);
        return proceed;
    }

    private Behavior insertAndGet(BehaviorRecord behaviorRecord) {

        Behavior behavior = new Behavior();
        wrapBehaviorAndAdd(behaviorRecord, behavior);

        th.set(behavior.getBehaviorId());
        return behavior;
    }

    private void updateSuccessStatus(Behavior behavior) {

        Behavior behavior1 = behaviorMapper.selectById(behavior.getBehaviorId());

        behavior1.setStatus(1);

        behaviorMapper.updateById(behavior1);

        String behaviorId = th.get();
        if(!StringUtils.isEmpty(behaviorId)){
           th.remove();
        }

    }

    private void wrapBehaviorAndAdd(BehaviorRecord behaviorRecord, Behavior behavior) {

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes servletRequestAttributes= (ServletRequestAttributes) requestAttributes;
        HttpServletRequest request = servletRequestAttributes.getRequest();
        String username = jwtService.getUsername(jwtService.getToken(request, "token"));

        Date visitTime = new Date();

        String modelName = behaviorRecord.modelName();

        String methodName = behaviorRecord.methodName();

        behavior.setMethodName(methodName);
        behavior.setModelName(modelName);
        behavior.setUsername(username);
        behavior.setVisiteTime(visitTime);

        behaviorMapper.insert(behavior);
    }

    @AfterThrowing(value = pt)
    public void afterThrowing(BehaviorRecord behaviorRecord){

        String behaviorId = th.get();
        if(!StringUtils.isEmpty(behaviorId)){

            Behavior behavior = behaviorMapper.selectById(behaviorId);
            behavior.setStatus(2);

            behaviorMapper.insert(behavior);
            th.remove();
        }
    }

}
