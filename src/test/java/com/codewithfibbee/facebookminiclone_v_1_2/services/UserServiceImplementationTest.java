package com.codewithfibbee.facebookminiclone_v_1_2.services;

import com.codewithfibbee.facebookminiclone_v_1_2.models.User;
import com.codewithfibbee.facebookminiclone_v_1_2.repositories.UserRepository;
import com.codewithfibbee.facebookminiclone_v_1_2.services.serviceImplementation.UserServiceImplementation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplementationTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;

    private UserServiceImplementation service;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        service = new UserServiceImplementation(userRepository, passwordEncoder);
    }

    @Test
    void registerUser_hashesPassword() {
        User user = new User();
        user.setEmail("a@b.com");
        user.setPassword("plaintext123");

        service.registerUser(user);

        verify(userRepository).save(any(User.class));
        assertThat(user.getPassword()).isNotEqualTo("plaintext123");
        assertThat(passwordEncoder.matches("plaintext123", user.getPassword())).isTrue();
    }

    @Test
    void authenticate_returnsUser_whenPasswordMatches() {
        User user = new User();
        user.setEmail("a@b.com");
        user.setPassword(passwordEncoder.encode("secret123"));
        when(userRepository.findByEmail("a@b.com")).thenReturn(user);

        User result = service.authenticate("a@b.com", "secret123");

        assertThat(result).isSameAs(user);
    }

    @Test
    void authenticate_returnsNull_whenPasswordWrong() {
        User user = new User();
        user.setPassword(passwordEncoder.encode("secret123"));
        when(userRepository.findByEmail("a@b.com")).thenReturn(user);

        assertThat(service.authenticate("a@b.com", "wrong")).isNull();
    }

    @Test
    void authenticate_returnsNull_whenUserNotFound() {
        when(userRepository.findByEmail("missing@b.com")).thenReturn(null);
        assertThat(service.authenticate("missing@b.com", "anything")).isNull();
    }
}
