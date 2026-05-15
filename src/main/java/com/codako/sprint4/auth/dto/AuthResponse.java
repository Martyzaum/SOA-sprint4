package com.codako.sprint4.auth.dto;

import com.codako.sprint4.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Resposta de autenticação com JWT")
public record AuthResponse(
        @Schema(description = "JWT a ser usado no header Authorization: Bearer <token>")
        String token,

        @Schema(description = "Instante de expiração do token (ISO-8601)")
        Instant expiresAt,

        @Schema(description = "Dados do usuário autenticado")
        UserResponse user
) {}
