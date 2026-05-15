package com.codako.sprint4.user;

import com.codako.sprint4.exception.NotFoundException;
import com.codako.sprint4.user.dto.UserResponse;
import com.codako.sprint4.user.entity.Role;
import com.codako.sprint4.user.entity.User;
import com.codako.sprint4.user.repository.UserRepository;
import com.codako.sprint4.user.service.UserServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks UserServiceImpl userService;

    @Test
    @DisplayName("getByEmail retorna dto quando usuário existe")
    void getByEmailFound() {
        User user = User.builder().id(1L).name("Marty").email("marty@x.com")
                .password("h").role(Role.USER).build();
        when(userRepository.findByEmail("marty@x.com")).thenReturn(Optional.of(user));

        UserResponse response = userService.getByEmail("marty@x.com");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("marty@x.com");
        assertThat(response.role()).isEqualTo(Role.USER);
    }

    @Test
    @DisplayName("getByEmail lança NotFoundException quando não existe")
    void getByEmailNotFound() {
        when(userRepository.findByEmail("ghost@x.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getByEmail("ghost@x.com"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("ghost@x.com");
    }

    @Test
    @DisplayName("listAll mapeia todos os usuários")
    void listAllReturnsAll() {
        User u1 = User.builder().id(1L).name("A").email("a@x.com").password("h").role(Role.ADMIN).build();
        User u2 = User.builder().id(2L).name("B").email("b@x.com").password("h").role(Role.USER).build();
        when(userRepository.findAll()).thenReturn(List.of(u1, u2));

        List<UserResponse> list = userService.listAll();

        assertThat(list).hasSize(2);
        assertThat(list).extracting(UserResponse::email).containsExactly("a@x.com", "b@x.com");
    }
}
