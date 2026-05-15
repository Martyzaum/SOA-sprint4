package com.codako.sprint4.security;

import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private static final String SECRET =
            "dGVzdC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9uLWp1c3QtZm9yLWp1bml0LXRlc3RzLXBhZGRpbmctMTIzNDU2Nzg=";

    private JwtServiceImpl jwtService;
    private SecurityUser principal;

    @BeforeEach
    void setUp() {
        jwtService = new JwtServiceImpl(SECRET, 3_600_000L, "sprint4-test");
        User user = User.builder()
                .id(1L)
                .name("Marty")
                .email("marty@example.com")
                .password("hash")
                .role(Role.USER)
                .build();
        principal = new SecurityUser(user);
    }

    @Test
    @DisplayName("gera token e extrai username corretamente")
    void generatesAndExtractsUsername() {
        String token = jwtService.generateToken(principal);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("marty@example.com");
        assertThat(jwtService.extractExpiration(token)).isAfter(Instant.now());
    }

    @Test
    @DisplayName("isValid retorna true para token recém-emitido")
    void freshTokenIsValid() {
        String token = jwtService.generateToken(principal);
        assertThat(jwtService.isValid(token, principal)).isTrue();
    }

    @Test
    @DisplayName("isValid retorna false para token já expirado")
    void expiredTokenIsInvalid() {
        JwtServiceImpl shortLived = new JwtServiceImpl(SECRET, 1L, "sprint4-test");
        String token = shortLived.generateToken(principal);
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        assertThat(shortLived.isValid(token, principal)).isFalse();
    }

    @Test
    @DisplayName("isValid retorna false para token assinado com outra chave")
    void tokenSignedByOtherKeyIsInvalid() {
        String otherSecret =
                "b3RoZXItc2VjcmV0LWp1c3QtZm9yLXRlc3QtcGFkZGluZy12ZXJ5LWxvbmctZW5vdWdoLWZvci1ocy1zaWduaW5n";
        JwtServiceImpl other = new JwtServiceImpl(otherSecret, 3_600_000L, "sprint4-test");
        String foreignToken = other.generateToken(principal);

        assertThat(jwtService.isValid(foreignToken, principal)).isFalse();
    }
}
