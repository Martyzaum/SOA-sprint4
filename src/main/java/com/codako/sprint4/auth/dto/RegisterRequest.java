package com.codako.sprint4.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload de criação de usuário")
public record RegisterRequest(
        @Schema(example = "Marty Zaum", description = "Nome completo do usuário")
        @NotBlank @Size(min = 2, max = 120)
        String name,

        @Schema(example = "marty@example.com", description = "E-mail único")
        @NotBlank @Email @Size(max = 180)
        String email,

        @Schema(example = "Senha@123", description = "Senha — mínimo 8 caracteres")
        @NotBlank @Size(min = 8, max = 100)
        String password
) {}
