package br.com.kaikycruz.stateful_auth_api.service;

import br.com.kaikycruz.stateful_auth_api.dto.AuthRequest;
import br.com.kaikycruz.stateful_auth_api.dto.AuthUserResponse;
import br.com.kaikycruz.stateful_auth_api.dto.TokenDTO;
import br.com.kaikycruz.stateful_auth_api.exception.AuthenticationException;
import br.com.kaikycruz.stateful_auth_api.exception.ValidationException;
import br.com.kaikycruz.stateful_auth_api.model.User;
import br.com.kaikycruz.stateful_auth_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static org.springframework.util.ObjectUtils.isEmpty;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;


    public TokenDTO login(AuthRequest authRequest) {
        var byUsername = findByUsername(authRequest.username());
        var accessToken = tokenService.createToken(byUsername.getUsername());
        validatePassword(authRequest.password(), byUsername.getPassword());
        return new TokenDTO(accessToken);
    }

    public TokenDTO validateToken(String accessToken) {
        validateExistingToken(accessToken);
        var valid = tokenService.validateAccessToken(accessToken);
        if (!valid) {
            throw new AuthenticationException("Invalid token");
        }
        return new TokenDTO(accessToken);
    }

    public AuthUserResponse getAuthenticatedUser(String accessToken) {
        validateExistingToken(accessToken);
        var tokenData = tokenService.getTokenData(accessToken);
        var byUsername = findByUsername(tokenData.username());
        return new AuthUserResponse(byUsername.getId(), byUsername.getUsername());
    }

    public void logout(String accessToken) {
        validateExistingToken(accessToken);
        tokenService.deleteRedisToken(accessToken);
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
