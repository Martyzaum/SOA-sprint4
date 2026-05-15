package com.codako.sprint4.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload de login")
public record LoginRequest(
        @Schema(example = "marty@example.com")
        @NotBlank @Email
        String email,

        @Schema(example = "Senha@123")
        @NotBlank
        String password
) {}
