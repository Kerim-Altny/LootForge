package com.lootforge.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

/**
 * WebClient Bean definition.
 * Used to make HTTP requests to external services like the D&D 5e API.
 *
 * Note: The D&D API returns 301 redirects on some endpoints.
 * Therefore, we configure the HTTP client to follow redirects.
 */
@Configuration
public class WebClientConfig {

    @SuppressWarnings("null")
    @Bean
    public WebClient webClient() {
        // Configure Reactor Netty HTTP client to follow redirects
        HttpClient httpClient = HttpClient.create()
                .followRedirect(true);

        return WebClient.builder()
                .baseUrl("https://www.dnd5eapi.co")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
