package moe.bemly.agriculture.exception;

import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.SQLException;

@ControllerAdvice
@Slf4j
public class GlobalException {

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public R handlerBusinessException(BusinessException businessException) {
        return R.error(businessException.getCode(), businessException.getMessage());
    }

    @ExceptionHandler(SQLException.class)
    @ResponseBody
    public R handlerSQLException(SQLException sqlException) {
        return R.error(ResponseCode.SQL_EXCEPTION.getCode(), ResponseCode.SQL_EXCEPTION.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public R handlerException(Exception exception) {

        log.error("出现了系统异常:{}", exception.getMessage());
        return R.error(ResponseCode.SYSTEM_EXCEPTION.getCode(), ResponseCode.SYSTEM_EXCEPTION.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseBody
    public R handlerAccessDeniedException() {
        return R.error(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(), ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());
    }

}
