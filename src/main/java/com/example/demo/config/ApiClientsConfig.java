package com.example.demo.config;

import java.net.http.HttpClient;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ApiClientsConfig {

    @Bean
    public RestClient coingeckoRestClient(@Value("${apis.coingecko.base-url}") String baseUrl) {
        return buildClient(baseUrl);
    }

    @Bean
    public RestClient frankfurterRestClient(@Value("${apis.frankfurter.base-url}") String baseUrl) {
        return buildClient(baseUrl);
    }

    private RestClient buildClient(String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(5));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
