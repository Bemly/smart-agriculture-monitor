package moe.bemly.agriculture.message.center.security.filter;

import com.alibaba.fastjson.JSON;
import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.manager.RedisManager;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import moe.bemly.agriculture.service.IJwtService;
import moe.bemly.agriculture.utils.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MessageAuthFilter extends OncePerRequestFilter {

    private static final String PERMISSION_PREFIX = "auth:permissions:";

    private final IJwtService jwtService;

    private final RedisManager redisManager;

    public MessageAuthFilter(IJwtService jwtService, RedisManager redisManager) {
        this.jwtService = jwtService;
        this.redisManager = redisManager;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/actuator/health") || path.startsWith("/iot/messageservice/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String token = request.getHeader("token");
        try {
            if (StringUtils.isEmpty(token)) {
                throw new IllegalArgumentException("缺少令牌");
            }
            String userId = jwtService.getId(token);
            String username = jwtService.getUsername(token);
            List<GrantedAuthority> authorities = loadAuthorities(username);
            SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(userId, null, authorities));
        } catch (Exception error) {
            SecurityContextHolder.clearContext();
            HttpResponseUtils.sendResponse(response, R.error(ResponseCode.UNAUTH_EXCEPTION.getCode(),
                    ResponseCode.UNAUTH_EXCEPTION.getMessage()));
            return;
        }

        try {
            chain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private List<GrantedAuthority> loadAuthorities(String username) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        String cached = redisManager.getString(PERMISSION_PREFIX + username);
        if (StringUtils.isEmpty(cached)) {
            return authorities;
        }
        List<String> values = JSON.parseArray(cached, String.class);
        if (values == null) {
            return authorities;
        }
        values.stream().filter(value -> !StringUtils.isEmpty(value))
                .forEach(value -> authorities.add(new SimpleGrantedAuthority(value)));
        return authorities;
    }
}
