package com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@Getter
@Setter
public class RefreshRequest {
    @NotBlank
    private String refreshToken;
}
