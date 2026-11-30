package br.com.kaikycruz.stateless_auth_api.dto;

public record AuthRequest(
        String username,
        String password
) {
}
