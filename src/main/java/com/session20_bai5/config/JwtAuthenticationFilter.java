package com.session20_bai5.config;

import com.session20_bai5.model.AuthSession;
import com.session20_bai5.repository.AuthSessionRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final AuthSessionRepository authSessionRepository;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, AuthSessionRepository authSessionRepository) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.authSessionRepository = authSessionRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();

        if (path.startsWith("/api/concert/bookings") || "/api/concert/auth/logout".equals(path)) {
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtTokenProvider.validateToken(token)) {
                    Claims claims = jwtTokenProvider.getClaims(token);
                    Long sessionId = claims.get("sessionId", Long.class);

                    if (sessionId != null) {
                        Optional<AuthSession> sessionOpt = authSessionRepository.findById(sessionId);
                        if (sessionOpt.isPresent() && !sessionOpt.get().isRevoked() && !sessionOpt.get().isExpired()) {
                            String email = claims.getSubject();
                            String role = claims.get("role", String.class);

                            List<SimpleGrantedAuthority> authorities = Stream.of(role)
                                    .filter(r -> r != null && !r.isEmpty())
                                    .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                                    .map(SimpleGrantedAuthority::new)
                                    .toList();

                            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                    email, null, authorities);
                            SecurityContextHolder.getContext().setAuthentication(auth);
                        } else {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.setContentType("application/json;charset=UTF-8");
                            response.getWriter().write("{\"error\": \"Phiên đăng nhập đã hết hạn hoặc bị thu hồi.\"}");
                            return;
                        }
                    } else {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setContentType("application/json;charset=UTF-8");
                        response.getWriter().write("{\"error\": \"Token không hợp lệ (thiếu sessionId).\"}");
                        return;
                    }
                } else {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"error\": \"Token không hợp lệ hoặc đã hết hạn.\"}");
                    return;
                }
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"error\": \"Yêu cầu xác thực tài khoản.\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
