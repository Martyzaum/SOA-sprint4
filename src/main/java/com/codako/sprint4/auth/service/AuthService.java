package com.codako.sprint4.auth.service;

import com.codako.sprint4.auth.dto.AuthResponse;
import com.codako.sprint4.auth.dto.LoginRequest;
import com.codako.sprint4.auth.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
