package io.webhookinbox.server.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;

@Component
public class AdminTokenFilter implements Filter {
    private final AntPathMatcher matcher = new AntPathMatcher();

    @Value("${app.adminToken}")
    private String adminToken;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();

        // Public endpoints (no auth required)
        if (matcher.match("/in/**", path) || matcher.match("/", path)) {
            chain.doFilter(req, res);
            return;
        }

        // Protect /api/** endpoints with admin token
        if (matcher.match("/api/**", path)) {
            String token = request.getHeader("X-Admin-Token");

            // Special case: allow ?token=... for SSE (EventSource cannot send headers)
            if (token == null || token.isBlank()) {
                token = request.getParameter("token");
            }

            if (token == null || !token.equals(adminToken)) {
                response.setStatus(401);
                response.getWriter().write("Unauthorized");
                return;
            }
        }

        // Continue filter chain if authorized
        chain.doFilter(req, res);
    }
}
