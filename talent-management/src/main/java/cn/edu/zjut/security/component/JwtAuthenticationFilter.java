package cn.edu.zjut.security.component;

import cn.edu.zjut.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService; // 添加这个注入

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        log.debug("处理请求: {} {}", request.getMethod(), request.getRequestURI());

        // 从请求头获取Token
        String authHeader = request.getHeader("Authorization");

        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            log.debug("从请求头获取到Token: {}", token.substring(0, Math.min(20, token.length())) + "...");

            try {
                // 验证Token
                if (jwtUtil.validateToken(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    String role = jwtUtil.getUserRoleFromToken(token);

                    log.debug("Token验证成功，用户名: {}, 角色: {}", username, role);

                    if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                        // 使用UserDetailsService加载用户详情
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                        // 创建认证对象
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );

                        // 设置认证信息
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        log.info("用户认证成功: {}, 角色: {}", username, role);
                    }
                } else {
                    log.warn("Token验证失败");
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"success\":false,\"message\":\"Token验证失败\"}");
                    return;
                }
            } catch (Exception e) {
                log.error("Token验证异常: {}", e.getMessage(), e);
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"success\":false,\"message\":\"Token验证失败\"}");
                return;
            }
        } else {
            log.debug("请求头中未找到有效的Authorization");
        }

        filterChain.doFilter(request, response);
    }

    /**
     * 跳过不需要过滤的请求
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        boolean shouldNotFilter = path.startsWith("/api/auth/") ||
                path.startsWith("/api/cross-organization-access/token/") ||
                path.startsWith("/swagger-ui/") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/webjars/") ||
                path.equals("/favicon.ico") ||
                path.equals("/error");

        log.debug("请求路径: {}, 是否跳过过滤: {}", path, shouldNotFilter);
        return shouldNotFilter;
    }
}