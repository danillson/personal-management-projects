package com.portfolio.integration.external;

import com.portfolio.integration.external.dto.ExternalMemberResponse;
import com.portfolio.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ExternalMemberClient {

    private final RestTemplate restTemplate;

    @Value("${portfolio.external-member-api.base-url}")
    private String baseUrl;

    public ExternalMemberResponse fetchById(Long externalId) {
        try {
            return restTemplate.getForObject(baseUrl + "/{id}", ExternalMemberResponse.class, externalId);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Membro não encontrado na API externa: " + externalId);
        }
    }
}
