package com.halukkilincer.userapi;

import com.halukkilincer.userapi.dto.CreateUserRequest;
import com.halukkilincer.userapi.entity.User;
import com.halukkilincer.userapi.exception.ConflictException;
import com.halukkilincer.userapi.exception.GlobalExceptionHandler;
import com.halukkilincer.userapi.repository.UserRepository;
import com.halukkilincer.userapi.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DuplicateEmailConflictTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void convertDatabaseUniquenessRaceToConflict() {
        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(false);
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("unique constraint"));

        ConflictException conflict = assertThrows(
                ConflictException.class,
                () -> userService.create(new CreateUserRequest("Duplicate", "dup@example.com")));

        assertEquals("Email already in use: dup@example.com", conflict.getMessage());
        assertInstanceOf(DataIntegrityViolationException.class, conflict.getCause());
    }

    @Test
    void mapUncaughtDataIntegrityViolationToHttp409() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        ResponseEntity<Map<String, Object>> response = handler.handleDataIntegrity(
                new DataIntegrityViolationException("unique constraint"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().get("status"));
    }
}
