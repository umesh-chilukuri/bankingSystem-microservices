package com.example.gateway.filter;

import org.slf4j.MDC;
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.cloud.gateway.filter.factory.rewrite.ModifyRequestBodyGatewayFilterFactory;
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.*;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

        String correlationId = getOrGenerateCorrelationId(exchange);


        // Add header to request
        exchange.getRequest().mutate()
                .header(CORRELATION_ID_HEADER, correlationId)
                .build();

        // Add to MDC for logging
        MDC.put(CORRELATION_ID_HEADER, correlationId);

        return chain.filter(exchange)
                .doFinally(signal -> MDC.clear());
    }

    private String getOrGenerateCorrelationId(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();

        // Get the header value. If it does not exist, getFirst() returns null.
        String correlationId = headers.getFirst(CORRELATION_ID_HEADER);

        if (correlationId != null) {
            return correlationId;
        }
        return UUID.randomUUID().toString();
    }

    @Override
    public int getOrder() {
        return -1; // Execute first
    }
}
