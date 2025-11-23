package com.xpurt.auth.application.usecase;

import com.xpurt.auth.application.dto.RegisterRequest;
import com.xpurt.auth.application.dto.AuthResponse;
import com.xpurt.auth.domain.model.Account;
import com.xpurt.auth.domain.repository.AccountRepository;
import com.xpurt.auth.domain.service.JwtService;
import com.xpurt.auth.domain.service.PasswordService;
import com.xpurt.common.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUseCaseTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private PasswordService passwordService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private RegisterUseCase registerUseCase;

    private RegisterRequest request;

    @BeforeEach
    void setUp() {
        request = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .type("CANDIDATE")
                .build();
    }

    @Test
    void shouldRegisterNewAccount() {
        // Given
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordService.hashPassword(anyString())).thenReturn("hashedPassword");
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            return Account.builder()
                    .id(UUID.randomUUID())
                    .email(account.getEmail())
                    .passwordHash(account.getPasswordHash())
                    .type(account.getType())
                    .active(account.isActive())
                    .createdAt(account.getCreatedAt())
                    .updatedAt(account.getUpdatedAt())
                    .build();
        });
        when(jwtService.generateAccessToken(any(Account.class), any())).thenReturn("accessToken");
        when(jwtService.generateRefreshToken(any(UUID.class))).thenReturn("refreshToken");

        // When
        AuthResponse response = registerUseCase.execute(request);

        // Then
        assertNotNull(response);
        assertEquals("accessToken", response.getAccessToken());
        assertEquals("refreshToken", response.getRefreshToken());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        when(accountRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // When/Then
        assertThrows(ValidationException.class, () -> registerUseCase.execute(request));
        verify(accountRepository, never()).save(any(Account.class));
    }
}

