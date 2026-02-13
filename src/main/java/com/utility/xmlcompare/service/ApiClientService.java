package com.utility.xmlcompare.service;

import com.utility.xmlcompare.config.ComparisonProperties.ApiConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class ApiClientService {

    private final RestTemplate restTemplate;
    private final ResourceLoader resourceLoader;

    public ApiClientService(RestTemplate restTemplate, ResourceLoader resourceLoader) {
        this.restTemplate = restTemplate;
        this.resourceLoader = resourceLoader;
    }

    public String fetchXmlResponse(ApiConfig apiConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(apiConfig.getUsername(), apiConfig.getPassword());

        if (apiConfig.getHeaders() != null) {
            apiConfig.getHeaders().forEach(headers::add);
        }

        String requestBody = "";
        if (apiConfig.getRequestBodyFile() != null && !apiConfig.getRequestBodyFile().isEmpty()) {
            try {
                Resource resource = resourceLoader.getResource(apiConfig.getRequestBodyFile());
                try (InputStream inputStream = resource.getInputStream()) {
                    requestBody = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to read request body file: " + apiConfig.getRequestBodyFile(), e);
            }
        }

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        return restTemplate.exchange(apiConfig.getUrl(), HttpMethod.POST, entity, String.class).getBody();
    }
}
