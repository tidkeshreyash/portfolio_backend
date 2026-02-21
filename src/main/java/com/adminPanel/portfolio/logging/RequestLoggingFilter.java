package com.adminPanel.portfolio.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        long startTime = System.currentTimeMillis();

        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);

        String username = getUsername();
        MDC.put("username", username);

        try {
            filterChain.doFilter(request, response);
        } finally {

            long duration = System.currentTimeMillis() - startTime;

            log.info("{} {} | user={} | status={} | time={}ms | ip={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    username,
                    response.getStatus(),
                    duration,
                    request.getRemoteAddr());

            MDC.clear();
        }
    }

    private String getUsername() {

        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }

        return "ANONYMOUS";
    }
}


