package com.security.AuthService.infrastructure.entrypoints.reactiveweb.controller;

import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.AuthResponse;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.LoginRequest;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.RefreshRequest;
import com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto.RegisterRequest;
import com.security.AuthService.infrastructure.security.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public Mono<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public Mono<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.getRefreshToken());
    }

    @PostMapping("/logout")
    public Mono<Void> logout(@Valid @RequestBody RefreshRequest request) {
        return authService.logout(request.getRefreshToken());
    }
}
