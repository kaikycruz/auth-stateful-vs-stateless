package br.com.kaikycruz.stateful_any_api.client;

import br.com.kaikycruz.stateful_any_api.dto.AuthUserResponse;
import br.com.kaikycruz.stateful_any_api.dto.TokenDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/api/v1/auth")
public interface TokenClient {

    @PostExchange("/token/validate")
    ResponseEntity<TokenDTO> validateToken(@RequestHeader("Authorization") String accessToken);

    @GetExchange("/user")
    ResponseEntity<AuthUserResponse> getAuthenticatedUser(@RequestHeader("Authorization") String accessToken);

}
