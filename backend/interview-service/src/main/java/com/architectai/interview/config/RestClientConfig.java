package com.architectai.interview.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class RestClientConfig {

    // Bring-your-own-key: a visitor may supply their own Anthropic API key from the browser
    // (see frontend's localStorage-backed key panel), sent as this header on every call that
    // triggers interview content generation. It is forwarded here, per-request, to ai-service
    // exactly like the Authorization bearer token below — never logged, never persisted, never
    // written to any entity/repository/audit trail. See docs/adr/0006-bring-your-own-anthropic-key.md.
    private static final String ANTHROPIC_KEY_HEADER = "X-Anthropic-Api-Key";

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
                    String anthropicApiKey = currentAnthropicApiKey();
                    if (anthropicApiKey != null && !anthropicApiKey.isBlank()) {
                        request.getHeaders().set(ANTHROPIC_KEY_HEADER, anthropicApiKey);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }

    private static String currentAnthropicApiKey() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest().getHeader(ANTHROPIC_KEY_HEADER);
        }
        return null;
    }
}
