package com.example.transactionservice.config;

import org.slf4j.MDC;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.ClientHttpRequestInterceptor;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class RestTemplateConfig {

    private static final String HEADER = "X-Correlation-ID";

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {

        RestTemplate template = new RestTemplate();

        // Add Correlation ID interceptor
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();

        interceptors.add((request, body, execution) -> {
            String cid = MDC.get(HEADER);
            if (cid != null) {
                request.getHeaders().add(HEADER, cid);
            }
            return execution.execute(request, body);
        });

        template.setInterceptors(interceptors);

        return template;
    }
}
