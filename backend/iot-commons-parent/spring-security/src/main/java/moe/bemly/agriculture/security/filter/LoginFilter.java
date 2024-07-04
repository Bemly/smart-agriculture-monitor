package moe.bemly.agriculture.security.filter;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.bo.AccountBo;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.entity.SecurityUser;
import moe.bemly.agriculture.security.entity.SecurityUserWithRoleNames;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.vo.LoginVo;
import lombok.extern.slf4j.Slf4j;
import moe.bemly.agriculture.service.ITokenService;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import org.springframework.util.StreamUtils;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Slf4j
public class LoginFilter extends UsernamePasswordAuthenticationFilter {

    private AuthenticationManager authenticationManager;

    private ITokenService tokenService;

    private AbstractRedisVisite abstractRedisVisite;

    public LoginFilter(AuthenticationManager authenticationManager, ITokenService tokenService, AbstractRedisVisite abstractRedisVisite) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.abstractRedisVisite=abstractRedisVisite;
        this.setPostOnly(true);

        this.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher("/iotservice/user/login", HttpMethod.POST.name()));
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {

        try {
            LoginVo user = getUserInfoByReq(request);

            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(JSON.toJSONString(user), user.getPassword());

            return this.authenticationManager.authenticate(token);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private LoginVo getUserInfoByReq(HttpServletRequest request) throws IOException {

        // 使用完整请求体，避免固定缓冲区截断登录参数。
        String sendStr = StreamUtils.copyToString(request.getInputStream(), java.nio.charset.StandardCharsets.UTF_8);
        return JSON.parseObject(sendStr, LoginVo.class);
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain, Authentication authResult) throws IOException, ServletException {

        SecurityUser securityUser=null;
        SecurityUserWithRoleNames securityUserWithRoleNames=null;
        AccountBo accountBo=null;

        String roleNames=null;
        Object principal = authResult.getPrincipal();

        List<String> roleAndPerms=null;

        if(principal instanceof SecurityUserWithRoleNames){
            securityUserWithRoleNames= (SecurityUserWithRoleNames) authResult.getPrincipal();
            accountBo = securityUserWithRoleNames.getAccountBo();

            roleNames=securityUserWithRoleNames.getRoleNames();
            roleAndPerms=securityUserWithRoleNames.getRoleAndPermList();
        }else{
            securityUser = (SecurityUser) authResult.getPrincipal();
            accountBo = securityUser.getAccountBo();
            roleAndPerms=securityUser.getRoleAndPermList();
        }

        String username = accountBo.getUsername();

        String id = accountBo.getUserId();

        String token = this.tokenService.createToken(null, username, String.valueOf(id));
        // 令牌只写入响应，不进入日志或其他持久化介质。

        String roleAndPermsJsonString = JSON.toJSONString(roleAndPerms);

        abstractRedisVisite.addRoleAndPermToRedis(username,roleAndPermsJsonString);

        R data = R.ok().data("token", token).data("username", username).data("id", id).data("role", StringUtils.isEmpty(roleNames)?"":roleNames.trim());
        HttpResponseUtils.sendResponse(response, data);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response, AuthenticationException failed) throws IOException, ServletException {
        R error = R.error(ResponseCode.USERNAME_PASSWORD_EXCEPTION.getCode(),
                ResponseCode.USERNAME_PASSWORD_EXCEPTION.getMessage());
        HttpResponseUtils.sendResponse(response,error);
    }
}
