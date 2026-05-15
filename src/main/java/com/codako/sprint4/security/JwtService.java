package com.codako.sprint4.security;

import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;

public interface JwtService {

    String generateToken(UserDetails userDetails);

    String extractUsername(String token);

    boolean isValid(String token, UserDetails userDetails);

    Instant extractExpiration(String token);
}
