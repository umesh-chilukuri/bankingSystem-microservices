package com.example.transactionservice.config;


import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * FeignConfig ensures that every outgoing Feign Client request
 * automatically contains the X-Correlation-ID header.
 *
 * This helps maintain traceability across microservices so that
 * logs can be correlated using a common request ID.
 */
@Configuration
public class FeignConfig {

    // Header name for correlation ID
    private static final String HEADER = "X-Correlation-ID";

    /**
     * This interceptor runs before every Feign request and adds
     * the correlation ID (if present in MDC) into the request headers.
     *
     * @return RequestInterceptor - used by Feign to modify outgoing requests
     */
    @Bean
    public RequestInterceptor correlationIdInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {

                // Extract correlation ID from the logging MDC
                String cid = MDC.get(HEADER);

                // Add header only if present (avoid null or empty)
                if (cid != null && !cid.isEmpty()) {
                    template.header(HEADER, cid);
                }
            }
        };
    }
}