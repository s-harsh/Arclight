package com.architectai.interview.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient aiServiceRestClient(@Value("${app.ai-service.base-url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                // ai-service now requires a valid JWT (same shared JWT_SECRET as every other
                // service), so forward the original caller's bearer token on this
                // server-to-server call instead of hitting ai-service unauthenticated.
                .requestInterceptor((request, body, execution) -> {
                    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                    if (authentication != null && authentication.getCredentials() instanceof String token && !token.isBlank()) {
                        request.getHeaders().setBearerAuth(token);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
