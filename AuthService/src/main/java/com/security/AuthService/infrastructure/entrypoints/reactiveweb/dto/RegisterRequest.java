package com.security.AuthService.infrastructure.entrypoints.reactiveweb.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class RegisterRequest {
    @Email
    @NotBlank
    private String email;
    @NotBlank @Size(min = 8)
    private String password;
}
