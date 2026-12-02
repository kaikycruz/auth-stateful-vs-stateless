package br.com.kaikycruz.stateless_auth_api.controller;

import br.com.kaikycruz.stateless_auth_api.dto.AuthRequest;
import br.com.kaikycruz.stateless_auth_api.dto.TokenDTO;
import br.com.kaikycruz.stateless_auth_api.service.AuthService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
@RequestMapping("api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login (@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("token/validate")
    public ResponseEntity<TokenDTO> validateToken(@RequestHeader("Authorization") String accessToken) {
        return ResponseEntity.ok(authService.validateToken(accessToken));
    }
}
