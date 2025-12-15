package com.banking_user_service.client;

import com.banking.common.dto.ApiResponse;
import com.banking_user_service.dto.RegisterCredentialRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class AuthServiceClient {

    private final RestTemplate restTemplate;
    private final String authServiceUrl;
    private final ObjectMapper objectMapper;

    public AuthServiceClient(@Value("${auth.service.url}") String authServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.authServiceUrl = authServiceUrl;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public ApiResponse<Void> registerCredentials(RegisterCredentialRequest request) {
        log.debug("Calling auth service to register credentials for: {}", request.getUsername());
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<RegisterCredentialRequest> entity = new HttpEntity<>(request, headers);
        
        try {
            return restTemplate.exchange(
                authServiceUrl + "/api/auth/register",
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<ApiResponse<Void>>() {}
            ).getBody();
        } catch (HttpClientErrorException e) {
            log.error("HTTP error during credential registration: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            
            // Try to parse the error response to extract the message
            try {
                ApiResponse<Void> errorResponse = objectMapper.readValue(
                    e.getResponseBodyAsString(), 
                    new com.fasterxml.jackson.core.type.TypeReference<ApiResponse<Void>>() {}
                );
                return errorResponse;
            } catch (Exception parseException) {
                log.warn("Failed to parse error response: {}", parseException.getMessage());
                return ApiResponse.error(e.getStatusText());
            }
        } catch (Exception e) {
            log.error("Unexpected error during credential registration: {}", e.getMessage());
            return ApiResponse.error("Failed to register credentials");
        }
    }

    public ApiResponse<Void> deleteCredentials(Long userId) {
        log.debug("Calling auth service to delete credentials for userId: {}", userId);
        
        try {
            return restTemplate.exchange(
                authServiceUrl + "/api/auth/credentials/" + userId,
                HttpMethod.DELETE,
                null,
                new ParameterizedTypeReference<ApiResponse<Void>>() {}
            ).getBody();
        } catch (HttpClientErrorException e) {
            log.error("HTTP error during credential deletion: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            
            // Try to parse the error response to extract the message
            try {
                ApiResponse<Void> errorResponse = objectMapper.readValue(
                    e.getResponseBodyAsString(), 
                    new com.fasterxml.jackson.core.type.TypeReference<ApiResponse<Void>>() {}
                );
                return errorResponse;
            } catch (Exception parseException) {
                log.warn("Failed to parse error response: {}", parseException.getMessage());
                return ApiResponse.error(e.getStatusText());
            }
        } catch (Exception e) {
            log.error("Unexpected error during credential deletion: {}", e.getMessage());
            return ApiResponse.error("Failed to delete credentials");
        }
    }
}
