package com.codako.sprint4;

import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@SpringBootApplication
public class Sprint4SoaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(Sprint4SoaApiApplication.class, args);
    }

    @Bean
    CommandLineRunner adminSeed(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin-seed.enabled:true}") boolean enabled,
            @Value("${app.admin-seed.email}") String email,
            @Value("${app.admin-seed.password}") String password,
            @Value("${app.admin-seed.name}") String name
    ) {
        return args -> {
            if (!enabled) return;
            if (userRepository.existsByEmail(email)) {
                log.info("Seed admin já existe ({}), skipping", email);
                return;
            }
            User admin = User.builder()
                    .name(name)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Seed admin criado: {} (senha em config)", email);
        };
    }
}
