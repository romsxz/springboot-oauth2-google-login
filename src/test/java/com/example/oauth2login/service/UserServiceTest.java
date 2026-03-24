package com.example.oauth2login.service;

import com.example.oauth2login.dto.UserDto;
import com.example.oauth2login.entity.AuthProvider;
import com.example.oauth2login.entity.Role;
import com.example.oauth2login.entity.User;
import com.example.oauth2login.exception.ResourceNotFoundException;
import com.example.oauth2login.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .name("John Doe")
                .email("john.doe@gmail.com")
                .imageUrl("https://lh3.googleusercontent.com/a/photo")
                .emailVerified(true)
                .provider(AuthProvider.GOOGLE)
                .providerId("google-123")
                .role(Role.USER)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("Should return UserDto when user is found by ID")
    void getUserById_whenUserExists_returnsUserDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        UserDto result = userService.getUserById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("John Doe");
        assertThat(result.getEmail()).isEqualTo("john.doe@gmail.com");
        assertThat(result.getProvider()).isEqualTo("GOOGLE");
        assertThat(result.getRole()).isEqualTo("USER");
        assertThat(result.getEmailVerified()).isTrue();

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user ID not found")
    void getUserById_whenUserNotFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    @DisplayName("Should return UserDto when user found by email")
    void getUserByEmail_whenUserExists_returnsUserDto() {
        when(userRepository.findByEmail("john.doe@gmail.com"))
                .thenReturn(Optional.of(testUser));

        UserDto result = userService.getUserByEmail("john.doe@gmail.com");

        assertThat(result.getEmail()).isEqualTo("john.doe@gmail.com");
        verify(userRepository, times(1)).findByEmail("john.doe@gmail.com");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when email not found")
    void getUserByEmail_whenUserNotFound_throwsException() {
        when(userRepository.findByEmail("unknown@gmail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByEmail("unknown@gmail.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should return list of all users")
    void getAllUsers_returnsListOfUserDtos() {
        User secondUser = User.builder()
                .id(2L)
                .name("Jane Smith")
                .email("jane.smith@gmail.com")
                .emailVerified(true)
                .provider(AuthProvider.GOOGLE)
                .role(Role.ADMIN)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userRepository.findAll()).thenReturn(List.of(testUser, secondUser));

        List<UserDto> result = userService.getAllUsers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("John Doe");
        assertThat(result.get(1).getName()).isEqualTo("Jane Smith");
        assertThat(result.get(1).getRole()).isEqualTo("ADMIN");

        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no users exist")
    void getAllUsers_whenNoUsers_returnsEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<UserDto> result = userService.getAllUsers();

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Should return total user count")
    void getTotalUserCount_returnsCount() {
        when(userRepository.count()).thenReturn(5L);

        long count = userService.getTotalUserCount();

        assertThat(count).isEqualTo(5L);
        verify(userRepository, times(1)).count();
    }
}
