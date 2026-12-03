package br.com.kaikycruz.stateless_any_api.dto;

public record AnyResponse(
        String status,
        Integer code,
        AuthUserResponse authUser
) {
}
