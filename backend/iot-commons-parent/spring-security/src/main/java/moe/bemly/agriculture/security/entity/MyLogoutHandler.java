package moe.bemly.agriculture.security.entity;

import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class MyLogoutHandler implements LogoutHandler {
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        R r=null;
        try {

            r=R.ok();
        }catch (Exception err){

           r=R.error();
        }

        HttpResponseUtils.sendResponse(response,r);
    }
}
