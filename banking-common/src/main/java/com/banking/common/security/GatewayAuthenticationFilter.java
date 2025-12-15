package com.banking.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authentication filter that trusts headers set by the API Gateway.
 * The Gateway validates JWT tokens and forwards user information as headers.
 */
@Slf4j
public class GatewayAuthenticationFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_NAME = "X-User-Name";
    public static final String HEADER_USER_ROLES = "X-User-Roles";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String userId = request.getHeader(HEADER_USER_ID);
            String username = request.getHeader(HEADER_USER_NAME);
            String role = request.getHeader(HEADER_USER_ROLES);

            if (StringUtils.hasText(username) && StringUtils.hasText(role)) {
                log.debug("Gateway headers found - User: {}, Role: {}", username, role);

                Long userIdLong = parseUserId(userId);
                List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + role)
                );

                UserPrincipal userPrincipal = new UserPrincipal(userIdLong, username, role);
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userPrincipal, null, authorities);
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                log.debug("User authenticated via gateway headers: {}", username);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication from gateway headers", ex);
        }

        filterChain.doFilter(request, response);
    }

    private Long parseUserId(String userId) {
        if (!StringUtils.hasText(userId)) return null;
        try {
            return Long.parseLong(userId);
        } catch (NumberFormatException e) {
            log.warn("Invalid user ID format: {}", userId);
            return null;
        }
    }
}

