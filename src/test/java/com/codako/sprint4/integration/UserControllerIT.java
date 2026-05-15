package com.codako.sprint4.integration;

import com.codako.sprint4.security.JwtService;
import com.codako.sprint4.security.SecurityUser;
import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIT {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setup() {
        userRepository.deleteAll();
        User admin = User.builder()
                .name("Admin").email("admin@x.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN).build();
        User user = User.builder()
                .name("Marty").email("user@x.com")
                .password(passwordEncoder.encode("User@123"))
                .role(Role.USER).build();
        userRepository.save(admin);
        userRepository.save(user);
        adminToken = jwtService.generateToken(new SecurityUser(admin));
        userToken = jwtService.generateToken(new SecurityUser(user));
    }

    @Test
    @DisplayName("GET /api/users/me retorna dados do usuário autenticado")
    void meReturnsAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/api/users/me").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@x.com"))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("GET /api/users sem token retorna 401")
    void listRequiresAuth() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("GET /api/users como USER retorna 403")
    void listForbiddenForRegularUser() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/users como ADMIN retorna lista")
    void listOkForAdmin() throws Exception {
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }
}
