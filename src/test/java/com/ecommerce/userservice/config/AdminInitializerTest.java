package com.ecommerce.userservice.config;

import com.ecommerce.userservice.model.User;
import com.ecommerce.userservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminInitializer adminInitializer;

    @Test
    void run_seedsAdmin_whenNoAdminExists() throws Exception {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        when(passwordEncoder.encode("Admin123!")).thenReturn("$2a$10$encodedadmin");

        adminInitializer.run();

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedAdmin = userCaptor.getValue();
        assertThat(savedAdmin.getEmail()).isEqualTo("admin@ecommerce.com");
        assertThat(savedAdmin.getRole()).isEqualTo("Admin");
        assertThat(savedAdmin.getPassword()).isEqualTo("$2a$10$encodedadmin");
    }

    @Test
    void run_doesNotSeedAdmin_whenAdminAlreadyExists() throws Exception {
        User existingAdmin = new User("Admin", "admin@ecommerce.com", "9999999999", "pass", "Admin");
        when(userRepository.findAll()).thenReturn(List.of(existingAdmin));

        adminInitializer.run();

        verify(userRepository, never()).save(any(User.class));
    }
}
