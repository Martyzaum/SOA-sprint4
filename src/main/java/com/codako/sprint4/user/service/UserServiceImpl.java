package com.codako.sprint4.user.service;

import com.codako.sprint4.exception.NotFoundException;
import com.codako.sprint4.user.dto.UserResponse;
import com.codako.sprint4.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse getByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(UserResponse::fromEntity)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado: " + email));
    }

    @Override
    public List<UserResponse> listAll() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromEntity)
                .toList();
    }
}
