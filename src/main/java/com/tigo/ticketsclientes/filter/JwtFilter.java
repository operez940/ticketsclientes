package com.tigo.ticketsclientes.filter;

import com.tigo.ticketsclientes.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String username = jwtUtil.extractUsername(token);
                String rol = jwtUtil.extractRol(token);
                request.setAttribute("username", username);
                request.setAttribute("rol", rol);

                // Crear objeto de autenticación para Spring Security
                String springRole = "ROLE_" + rol;
                java.util.List<org.springframework.security.core.authority.SimpleGrantedAuthority> authorities =
                        java.util.Collections.singletonList(new org.springframework.security.core.authority.SimpleGrantedAuthority(springRole));
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken =
                        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(username, null, authorities);
                org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Token inválido");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(@org.springframework.lang.NonNull HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.equals("/api/auth/login");
    }
}
