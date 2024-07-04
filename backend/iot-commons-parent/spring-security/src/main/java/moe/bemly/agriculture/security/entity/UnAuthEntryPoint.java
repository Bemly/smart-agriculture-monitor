package moe.bemly.agriculture.security.entity;

import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class UnAuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {

        R error = R.error(ResponseCode.UNAUTHORIZATION_EXCEPTION.getCode(),
                ResponseCode.UNAUTHORIZATION_EXCEPTION.getMessage());

        HttpResponseUtils.sendResponse(response,error);
    }
}
