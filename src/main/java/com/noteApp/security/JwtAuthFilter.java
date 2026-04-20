package com.noteApp.security;

import com.noteApp.model.User;
import com.noteApp.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    @NullMarked
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            log.info("Incoming request URI: {}", request.getRequestURI());

            final String requestTokenHeader = request.getHeader("Authorization");
            log.info("Authorization header: {}", requestTokenHeader);

            if (requestTokenHeader == null || !requestTokenHeader.startsWith("Bearer ")) {
                log.warn("No Bearer token found, skipping auth");
                filterChain.doFilter(request, response);
                return;
            }

            String token = requestTokenHeader.substring(7);
            String username = jwtService.getUsernameFromToken(token);
            log.info("Username extracted from token: {}", username);

            if (username != null) {
                User user = userRepository.findByUsername(username).orElseThrow();
                log.info("User found: {}, authorities: {}", user.getUsername(), user.getRole());

                UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                        .username(user.getUsername())
                        .password(user.getPassword())
                        .authorities(user.getRole())
                        .build();

                UsernamePasswordAuthenticationToken upaToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(upaToken);
                log.info("Authentication set successfully");
            }

            filterChain.doFilter(request, response);
        } catch (Exception e) {
            log.warn("Exception in JwtAuthFilter: {}", e.getMessage());
            handlerExceptionResolver.resolveException(request, response, null, e);
        }
    }
}