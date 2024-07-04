package moe.bemly.agriculture.security.filter;

import moe.bemly.agriculture.enum1.ResponseCode;
import moe.bemly.agriculture.result.R;
import moe.bemly.agriculture.security.utils.HttpResponseUtils;
import moe.bemly.agriculture.service.IJwtService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final IJwtService jwtService;

    public JwtAuthenticationFilter(IJwtService jwtService) {
        this.jwtService = jwtService;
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
            if (token == null || token.trim().isEmpty()) {
                throw new IllegalArgumentException("缺少令牌");
            }
            String userId = jwtService.getId(token);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    userId, null, Collections.emptyList()));
        } catch (Exception err) {
            SecurityContextHolder.clearContext();
            HttpResponseUtils.sendResponse(response, R.error(ResponseCode.UNAUTH_EXCEPTION.getCode(),
                    ResponseCode.UNAUTH_EXCEPTION.getMessage()));
            return;
        }
        try {
            chain.doFilter(request, response);
        } finally {
            // 请求结束清理线程上下文，避免复用线程时继承认证状态。
            SecurityContextHolder.clearContext();
        }
    }
}
