package br.com.kaikycruz.stateful_auth_api.controller;

import br.com.kaikycruz.stateful_auth_api.dto.AuthRequest;
import br.com.kaikycruz.stateful_auth_api.dto.AuthUserResponse;
import br.com.kaikycruz.stateful_auth_api.dto.TokenDTO;
import br.com.kaikycruz.stateful_auth_api.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<TokenDTO> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/token/validate")
    public ResponseEntity<TokenDTO> validateToken(@RequestHeader ("Authorization") String accessToken) {
        return ResponseEntity.ok(authService.validateToken(accessToken));
    }

    @PostMapping("/logout")
    public ResponseEntity<HashMap<String, Object>> logout(@RequestHeader("Authorization") String accessToken) {
        authService.logout(accessToken);
        var response = new HashMap<String, Object>();
        response.put("message", "Logout successful");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user")
    public ResponseEntity<AuthUserResponse> getAuthenticatedUser(@RequestHeader("Authorization") String accessToken) {
        return ResponseEntity.ok(authService.getAuthenticatedUser(accessToken));
    }
}
