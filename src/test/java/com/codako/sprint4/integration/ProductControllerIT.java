package com.codako.sprint4.integration;

import com.codako.sprint4.product.dto.ProductRequest;
import com.codako.sprint4.product.repository.ProductRepository;
import com.codako.sprint4.security.JwtService;
import com.codako.sprint4.security.SecurityUser;
import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductControllerIT {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired ProductRepository productRepository;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
        userRepository.deleteAll();
        User admin = User.builder()
                .name("Admin").email("admin@x.com")
                .password(passwordEncoder.encode("Admin@123"))
                .role(Role.ADMIN).build();
        User user = User.builder()
                .name("User").email("user@x.com")
                .password(passwordEncoder.encode("User@123"))
                .role(Role.USER).build();
        userRepository.save(admin);
        userRepository.save(user);
        adminToken = jwtService.generateToken(new SecurityUser(admin));
        userToken = jwtService.generateToken(new SecurityUser(user));
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    @DisplayName("ADMIN cria produto via POST /api/products → 201")
    void adminCanCreate() throws Exception {
        ProductRequest req = new ProductRequest("Caneca", "300ml", new BigDecimal("29.90"), 5, true);
        mockMvc.perform(post("/api/products")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Caneca"));
    }

    @Test
    @DisplayName("USER (não ADMIN) recebe 403 ao tentar criar produto")
    void userCannotCreate() throws Exception {
        ProductRequest req = new ProductRequest("Caneca", "300ml", new BigDecimal("29.90"), 5, true);
        mockMvc.perform(post("/api/products")
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("USER autenticado consegue listar /api/products")
    void userCanList() throws Exception {
        mockMvc.perform(get("/api/products")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("ADMIN remove produto via DELETE → 204")
    void adminCanDelete() throws Exception {
        ProductRequest req = new ProductRequest("Para deletar", null,
                new BigDecimal("10.00"), 1, true);
        String body = mockMvc.perform(post("/api/products")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();
        Long id = objectMapper.readTree(body).get("id").asLong();

        mockMvc.perform(delete("/api/products/{id}", id)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/products/{id}", id)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNotFound());
    }
}
