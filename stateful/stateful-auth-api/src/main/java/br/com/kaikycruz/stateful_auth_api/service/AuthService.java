package br.com.kaikycruz.stateful_auth_api.service;

import br.com.kaikycruz.stateful_auth_api.dto.AuthRequest;
import br.com.kaikycruz.stateful_auth_api.dto.AuthUserResponse;
import br.com.kaikycruz.stateful_auth_api.dto.TokenDTO;
import br.com.kaikycruz.stateful_auth_api.exception.AuthenticationException;
import br.com.kaikycruz.stateful_auth_api.exception.ValidationException;
import br.com.kaikycruz.stateful_auth_api.model.User;
import br.com.kaikycruz.stateful_auth_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;


    public TokenDTO login(AuthRequest authRequest) {
        log.info("Iniciando login para o usuário: {}", authRequest.username());
        var byUsername = findByUsername(authRequest.username());
        var accessToken = tokenService.createToken(byUsername.getUsername());
        validatePassword(authRequest.password(), byUsername.getPassword());
        log.info("Login bem-sucedido para o usuário: {}", authRequest.username());
        return new TokenDTO(accessToken);
    }

    public TokenDTO validateToken(String accessToken) {
        log.info("Validando token: {}", accessToken);
        validateExistingToken(accessToken);
        var valid = tokenService.validateAccessToken(accessToken);
        if (!valid) {
            log.warn("Token inválido: {}", accessToken);
            throw new AuthenticationException("Invalid token");
        }
        log.info("Token válido: {}", accessToken);
        return new TokenDTO(accessToken);
    }

    public AuthUserResponse getAuthenticatedUser(String accessToken) {
        log.info("Obtendo usuário autenticado para o token: {}", accessToken);
        validateExistingToken(accessToken);
        var tokenData = tokenService.getTokenData(accessToken);
        var byUsername = findByUsername(tokenData.username());
        log.info("Usuário autenticado encontrado: {}", byUsername.getUsername());
        return new AuthUserResponse(byUsername.getId(), byUsername.getUsername());
    }

    public void logout(String accessToken) {
        log.info("Realizando logout para o token: {}", accessToken);
        validateExistingToken(accessToken);
        tokenService.deleteRedisToken(accessToken);
        log.info("Logout concluído para o token: {}", accessToken);
    }


    private User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ValidationException("User not found"));
    }

    private void validatePassword(String rawPassword, String encodedPassword) {
        if (isEmpty(rawPassword)) {
            throw new ValidationException("Password is required");
        }
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new ValidationException("Invalid password");
        }
    }

    private void validateExistingToken(String accessToken) {
        if (isEmpty(accessToken)) {
            throw new ValidationException("Token is required");
        }
    }
}
