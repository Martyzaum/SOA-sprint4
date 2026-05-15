package com.codako.sprint4.auth.service;

import com.codako.sprint4.auth.dto.AuthResponse;
import com.codako.sprint4.auth.dto.LoginRequest;
import com.codako.sprint4.auth.dto.RegisterRequest;
import com.codako.sprint4.exception.BusinessException;
import com.codako.sprint4.security.JwtService;
import com.codako.sprint4.security.SecurityUser;
import com.codako.sprint4.user.dto.UserResponse;
import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("E-mail já cadastrado: " + request.email());
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();
        User saved = userRepository.save(user);

        SecurityUser principal = new SecurityUser(saved);
        String token = jwtService.generateToken(principal);
        return new AuthResponse(token, jwtService.extractExpiration(token), UserResponse.fromEntity(saved));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        SecurityUser principal = (SecurityUser) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        return new AuthResponse(
                token,
                jwtService.extractExpiration(token),
                UserResponse.fromEntity(principal.getDomainUser())
        );
    }
}
