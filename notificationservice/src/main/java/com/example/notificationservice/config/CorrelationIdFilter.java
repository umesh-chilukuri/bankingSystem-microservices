package com.example.notificationservice.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationIdFilter implements Filter {

    private static final String HEADER = "X-Correlation-ID";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest http = (HttpServletRequest) request;

        String cid = http.getHeader(HEADER);

        if (cid == null || cid.isEmpty()) {
            cid = UUID.randomUUID().toString();  // fallback
        }

        MDC.put(HEADER, cid);

        chain.doFilter(request, response);

        MDC.clear();
    }
}
