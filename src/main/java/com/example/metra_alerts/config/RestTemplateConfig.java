package com.example.metra_alerts.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${metra.url}")String url,
            @Value("${metra.username:dev}")String username,
            @Value("${metra.password:dev}")String password
    ) {
        return restTemplateBuilder
                .rootUri(url)
                .basicAuthentication(username, password)
                .readTimeout(Duration.ofSeconds(30))
                .build();
    }
}
