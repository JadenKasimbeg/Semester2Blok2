package com.election.backendjava.test;

import com.election.backendjava.Controllers.UserController;
import com.election.backendjava.Models.User;
import com.election.backendjava.Repositories.UserRepository;
import com.election.backendjava.Services.UserService;
import com.election.backendjava.Utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerUser_EmailAlreadyExists_ReturnsBadRequest() {
        User user = new User("test@email.com", "Test123!", "Test");
        when(userService.emailExists(user.getEmail())).thenReturn(true);

        ResponseEntity<?> response = userController.registerUser(user);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Email already in use.", response.getBody());
    }

    @Test
    void registerUser_WeakPassword_ReturnsBadRequest() {
        User user = new User("new@email.com", "weak", "New");
        when(userService.emailExists(user.getEmail())).thenReturn(false);
        when(userService.isStrongPassword(user.getPassword())).thenReturn(false);

        ResponseEntity<?> response = userController.registerUser(user);

        assertEquals(400, response.getStatusCodeValue());
        assertTrue(response.getBody().toString().contains("Wachtwoord moet minstens"));
    }

    @Test
    void registerUser_ValidData_ReturnsOk() {
        User user = new User("new@email.com", "StrongPass1!", "New");
        when(userService.emailExists(user.getEmail())).thenReturn(false);
        when(userService.isStrongPassword(user.getPassword())).thenReturn(true);
        when(userService.save(user)).thenReturn(user);

        ResponseEntity<?> response = userController.registerUser(user);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(user, response.getBody());
    }

    @Test
    void login_InvalidCredentials_ReturnsUnauthorized() {
        User input = new User("test@email.com", "wrongpass", null);
        User dbUser = new User("test@email.com", "encodedpass", "Test");

        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(dbUser));
        when(passwordEncoder.matches(input.getPassword(), dbUser.getPassword())).thenReturn(false);

        ResponseEntity<?> response = userController.login(input);

        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Invalid credentials", response.getBody());
    }

    @Test
    void login_EmailNotFound_ReturnsUnauthorized() {
        when(userRepository.findByEmail("missing@email.com")).thenReturn(Optional.empty());

        User input = new User("missing@email.com", "irrelevant", null);
        ResponseEntity<?> response = userController.login(input);

        assertEquals(401, response.getStatusCodeValue());
        assertEquals("Invalid credentials", response.getBody());
    }

    @Test
    void login_ValidCredentials_ReturnsTokenAndName() {
        // Arrange
        User input = new User();
        input.setEmail("test@email.com");
        input.setPassword("rawpass");

        User dbUser = new User();
        dbUser.setEmail("test@email.com");
        dbUser.setPassword("encodedpass");
        dbUser.setName("Test");

        when(userRepository.findByEmail("test@email.com")).thenReturn(Optional.of(dbUser));
        when(passwordEncoder.matches("rawpass", "encodedpass")).thenReturn(true);
        when(jwtUtil.generateToken("test@email.com")).thenReturn("mockedToken");

        // Act
        ResponseEntity<?> response = userController.login(input);

        // Assert
        assertEquals(200, response.getStatusCodeValue());
        var body = (Map<?, ?>) response.getBody();
        assertEquals("mockedToken", body.get("token"));
        assertEquals("Test", body.get("name"));
    }

}
