package moe.bemly.agriculture.security.filter;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.status.AbstractRedisVisite;
import moe.bemly.agriculture.security.status.AbstractUserStatus;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import moe.bemly.agriculture.utils.StringUtils;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.service.ITokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AuthFilter extends BasicAuthenticationFilter {

    private ITokenService tokenService;

    private IJwtService jwtService;

    private AbstractUserStatus abstractUserStatus;

    private AbstractRedisVisite abstractRedisVisite;

    public AuthFilter(AuthenticationManager authenticationManager,ITokenService tokenService, IJwtService jwtService,AbstractUserStatus abstractUserStatus,AbstractRedisVisite abstractRedisVisite) {
        super(authenticationManager);
        this.tokenService=tokenService;
        this.jwtService=jwtService;
        this.abstractUserStatus=abstractUserStatus;
        this.abstractRedisVisite=abstractRedisVisite;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException {

        String token = request.getHeader("token");

        boolean b = this.tokenService.verifyToken(token);
        if(!b){

            R error = R.error(ResponseCode.UNAUTH_EXCEPTION.getCode(),
                    ResponseCode.UNAUTH_EXCEPTION.getMessage());

            HttpResponseUtils.sendResponse(response,error);
            return ;
        }

        boolean userStatus = abstractUserStatus.getUserStatus(jwtService.getUsername(token));
        if(!userStatus){

            R error = R.error(ResponseCode.USER_NOT_FOUND_EXCEPTION.getCode(),
                    ResponseCode.USER_NOT_FOUND_EXCEPTION.getMessage());
            HttpResponseUtils.sendResponse(response,error);
            return ;
        }

        String userId=this.jwtService.getId(token);

        String username = this.jwtService.getUsername(token);

        List<GrantedAuthority> grantedAuthorityList=getRoleAndPermsFromRedis(username);

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userId, username, grantedAuthorityList);

        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        try {
            chain.doFilter(request, response);
        } finally {
            // 请求结束清理线程上下文，避免线程复用导致认证状态串号。
            SecurityContextHolder.clearContext();
        }
    }

    private List<GrantedAuthority> getRoleAndPermsFromRedis(String username) {

        List<GrantedAuthority> grantedAuthorityList=new ArrayList<>();

        String roleAndPermsJsonStr = abstractRedisVisite.getRoleAndPermsFromRedis(username);

        if (StringUtils.isEmpty(roleAndPermsJsonStr)) {
            return grantedAuthorityList;
        }
        List<String> stringList = JSON.parseArray(roleAndPermsJsonStr, String.class);
        if (stringList == null) {
            return grantedAuthorityList;
        }

        stringList.stream().forEach(p->{
            if(!StringUtils.isEmpty(p)){
                GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(p);
                grantedAuthorityList.add(grantedAuthority);
            }
        });
        return grantedAuthorityList;
    }
}
