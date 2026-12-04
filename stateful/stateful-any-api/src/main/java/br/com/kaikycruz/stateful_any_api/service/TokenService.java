package br.com.kaikycruz.stateful_any_api.service;

import br.com.kaikycruz.stateful_any_api.client.TokenClient;
import br.com.kaikycruz.stateful_any_api.dto.AuthUserResponse;
import br.com.kaikycruz.stateful_any_api.exception.AuthenticationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenClient tokenClient;

    public void validateToken(String accessToken) {
        try {
            log.info("Validating token: {}", accessToken);
            var response = tokenClient.validateToken(accessToken);
            log.info("Token is valid: {}", response.getBody().accessToken());
        } catch (Exception e) {
            log.error("Error validating token: {}", e.getMessage());
            throw new AuthenticationException("Auth error: " + e.getMessage());
        }
    }

    public AuthUserResponse getAuthenticatedUser(String accessToken) {
        try {
            log.info("Getting authenticated user for token: {}", accessToken);
            var response = tokenClient.getAuthenticatedUser(accessToken);
            log.info("Authenticated user: {}", response.getBody());
            return response.getBody();
        } catch (Exception e) {
            log.error("Error getting authenticated user: {}", e.getMessage());
            throw new AuthenticationException("Auth error: " + e.getMessage());
        }
    }

}
