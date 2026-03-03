package com.security.AuthService.infrastructure.security;

import com.security.AuthService.infrastructure.drivenadapters.r2dbc.entity.User;
import com.security.AuthService.infrastructure.drivenadapters.r2dbc.repository.UserRepository;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.AuthResponse;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.LoginRequest;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.RegisterRequest;
import com.security.AuthService.infrastructure.security.jwt.JwtService;
import com.security.AuthService.infrastructure.security.jwt.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService  refreshTokenService;

    public Mono<AuthResponse> register(RegisterRequest  registerRequest) {
        return userRepository.existsByEmail(registerRequest.getEmail())
                .flatMap(exists -> {
                    if (exists) return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered"));
                    User newUser = User.builder()
                            .email(registerRequest.getEmail())
                            .roles("ROLE_USER")
                            .password(passwordEncoder.encode(registerRequest.getPassword()))
                            .enabled(true)
                            .build();
                    return userRepository.save(newUser);
                })
                .flatMap(saved -> buildResponse(saved));
    }

    public Mono<AuthResponse> login(LoginRequest loginRequest) {
        return userRepository.findByEmail(loginRequest.getEmail())
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials")))
                .flatMap(user -> {
                    if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                        return Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
                    }
                    return buildResponse(user);
                });
    }

    public Mono<AuthResponse> refresh(String refreshToken) {
        return refreshTokenService.validateAndGet(refreshToken)
                .flatMap(rt -> refreshTokenService.revoke(refreshToken)  // rotación: invalida el anterior
                        .then(userRepository.findById(rt.getUserId())))
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found")))
                .flatMap(user -> buildResponse(user));
    }

    // Logout:
    public Mono<Void> logout(String refreshToken) {
        return refreshTokenService.revoke(refreshToken);
    }

    private Mono<AuthResponse> buildResponse(User user) {
        String accessToken  = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return refreshTokenService.save(refreshToken, user.getId())
                .thenReturn(AuthResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .tokenType("Bearer")
                        .expiresIn(900L)
                        .build());
    }
}
