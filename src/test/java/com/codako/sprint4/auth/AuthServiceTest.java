package com.codako.sprint4.auth;

import com.codako.sprint4.auth.dto.AuthResponse;
import com.codako.sprint4.auth.dto.LoginRequest;
import com.codako.sprint4.auth.dto.RegisterRequest;
import com.codako.sprint4.auth.service.AuthServiceImpl;
import com.codako.sprint4.exception.BusinessException;
import com.codako.sprint4.security.JwtService;
import com.codako.sprint4.security.SecurityUser;
import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @Mock AuthenticationManager authenticationManager;

    @InjectMocks AuthServiceImpl authService;

    @Test
    @DisplayName("register: cria usuário com senha em BCrypt e role USER, retornando token")
    void registerCreatesUserAndReturnsToken() {
        RegisterRequest req = new RegisterRequest("Marty", "marty@x.com", "Senha@123");
        when(userRepository.existsByEmail("marty@x.com")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("$2a$bcrypt-hash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });
        when(jwtService.generateToken(any())).thenReturn("jwt.token");
        Instant expiresAt = Instant.now().plusSeconds(3600);
        when(jwtService.extractExpiration("jwt.token")).thenReturn(expiresAt);

        AuthResponse response = authService.register(req);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("Marty");
        assertThat(saved.getEmail()).isEqualTo("marty@x.com");
        assertThat(saved.getPassword()).isEqualTo("$2a$bcrypt-hash");
        assertThat(saved.getRole()).isEqualTo(Role.USER);

        assertThat(response.token()).isEqualTo("jwt.token");
        assertThat(response.expiresAt()).isEqualTo(expiresAt);
        assertThat(response.user().email()).isEqualTo("marty@x.com");
    }

    @Test
    @DisplayName("register: lança BusinessException se e-mail já existe")
    void registerFailsWhenEmailExists() {
        RegisterRequest req = new RegisterRequest("Marty", "dup@x.com", "Senha@123");
        when(userRepository.existsByEmail("dup@x.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("já cadastrado");

        verify(userRepository, never()).save(any());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    @DisplayName("login: delega ao AuthenticationManager e gera token")
    void loginAuthenticatesAndIssuesToken() {
        LoginRequest req = new LoginRequest("marty@x.com", "Senha@123");
        User user = User.builder().id(7L).name("Marty").email("marty@x.com")
                .password("hash").role(Role.USER).build();
        SecurityUser principal = new SecurityUser(user);
        UsernamePasswordAuthenticationToken authResult =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(authResult);
        when(jwtService.generateToken(principal)).thenReturn("tk");
        Instant expiresAt = Instant.now().plusSeconds(60);
        when(jwtService.extractExpiration("tk")).thenReturn(expiresAt);

        AuthResponse response = authService.login(req);

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertThat(response.token()).isEqualTo("tk");
        assertThat(response.user().email()).isEqualTo("marty@x.com");
        assertThat(response.user().role()).isEqualTo(Role.USER);
    }

    @Test
    @DisplayName("login: propaga BadCredentialsException quando manager rejeita")
    void loginPropagatesBadCredentials() {
        LoginRequest req = new LoginRequest("marty@x.com", "errada");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BadCredentialsException.class);

        verify(jwtService, never()).generateToken(any());
        verify(passwordEncoder, never()).encode(anyString());
        verify(jwtService, never()).extractExpiration(eq("tk"));
    }
}
