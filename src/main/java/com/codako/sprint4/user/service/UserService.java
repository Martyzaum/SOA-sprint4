package com.codako.sprint4.user.service;

import com.codako.sprint4.user.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse getByEmail(String email);

    List<UserResponse> listAll();
}
