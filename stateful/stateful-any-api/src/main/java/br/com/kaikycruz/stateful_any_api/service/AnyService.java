package br.com.kaikycruz.stateful_any_api.service;

import br.com.kaikycruz.stateful_any_api.dto.AnyResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnyService {

    private final TokenService tokenService;


    public AnyResponse getData(String accessToken) {
        log.info("GetData with accessToken: {}", accessToken);
        tokenService.validateToken(accessToken);
        log.info("Token is valid: {}", accessToken);
        var authUser = tokenService.getAuthenticatedUser(accessToken);
        log.info("Authenticated user: {}", authUser);
        HttpStatus ok = HttpStatus.OK;
        log.info("Returning response with code: {} and code: {}", ok.name(), ok.value());
        return new AnyResponse(ok.name(), ok.value(), authUser);
    }
}



