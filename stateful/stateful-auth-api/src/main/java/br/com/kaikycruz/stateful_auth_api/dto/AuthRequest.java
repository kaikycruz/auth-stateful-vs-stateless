package br.com.kaikycruz.stateful_auth_api.dto;

public record AuthRequest(
        String username,
        String password
) {
}
