package br.com.kaikycruz.stateful_any_api.dto;

public record AnyResponse(
        String status,
        Integer code,
        AuthUserResponse authUserResponse
) {
}
