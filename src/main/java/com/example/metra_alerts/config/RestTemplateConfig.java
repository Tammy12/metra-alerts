package com.example.metra_alerts.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(
            RestTemplateBuilder restTemplateBuilder,
            @Value("${metra.username:dev}")String username,
            @Value("${metra.password:dev}")String password
    ) {
        return restTemplateBuilder.basicAuthentication(username, password).build();
    }
}
