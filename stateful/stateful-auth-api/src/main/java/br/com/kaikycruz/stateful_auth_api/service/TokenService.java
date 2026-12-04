package br.com.kaikycruz.stateful_auth_api.service;

import br.com.kaikycruz.stateful_auth_api.dto.TokenData;
import br.com.kaikycruz.stateful_auth_api.exception.AuthenticationException;
import br.com.kaikycruz.stateful_auth_api.exception.ValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private static final String EMPTY_SPACE = " ";
    private static final Integer TOKEN_INDEX = 1;
    private static final Long ONE_DAY_IN_SECONDS = 86400L;

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;

    public String createToken(String username) {
        log.info("Creating token for username: {}", username);
        var accessToken = UUID.randomUUID().toString();
        var data = new TokenData(username);
        var jsonData = getJsonData(data);
        redisTemplate.opsForValue().set(accessToken, jsonData);
        redisTemplate.expireAt(accessToken, Instant.now().plusSeconds(ONE_DAY_IN_SECONDS));
        log.info("Token created successfully: {}", accessToken);
        return accessToken;
    }

    public TokenData getTokenData(String token) {
        log.info("Retrieving token data for token: {}", token);
        var accessToken = extractToken(token);
        var jsonString = getRedisTokenValue(accessToken);
        try {
            var tokenData = objectMapper.readValue(jsonString, TokenData.class);
            log.info("Token data retrieved successfully for token: {}", accessToken);
            return tokenData;
        } catch (Exception e) {
            log.error("Error extracting authenticated user data from token: {}", token, e);
            throw new AuthenticationException("Error extracting authenticated user data from token" + e);
        }
    }

    public void deleteRedisToken(String token) {
        log.info("Deleting token from Redis: {}", token);
        var accessToken = extractToken(token);
        redisTemplate.delete(accessToken);
        log.info("Token deleted successfully: {}", accessToken);
    }

    public boolean validateAccessToken(String token) {
        log.info("Validating access token: {}", token);
        var accessToken = extractToken(token);
        var data = getRedisTokenValue(accessToken);
        boolean isValid = !isEmpty(data);
        log.info("Token validation result for {}: {}", accessToken, isValid);
        return isValid;
    }


    private String extractToken(String token) {
        if (isEmpty(token)) {
            throw new ValidationException("Token is required");
        }
        if (token.contains(EMPTY_SPACE)) {
            return token.split(EMPTY_SPACE)[TOKEN_INDEX];
        }

        return token;
    }

    private String getJsonData(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new RuntimeException("Error converting payload to JSON", e);
        }
    }

    private String getRedisTokenValue(String token) {
        return redisTemplate.opsForValue().get(token);
    }
}
