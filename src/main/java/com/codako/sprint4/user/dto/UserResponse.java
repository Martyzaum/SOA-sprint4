package com.codako.sprint4.user.dto;

import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Representação pública do usuário (sem senha)")
public record UserResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Marty Zaum") String name,
        @Schema(example = "marty@example.com") String email,
        @Schema(example = "USER") Role role,
        LocalDateTime createdAt
) {
    public static UserResponse fromEntity(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
