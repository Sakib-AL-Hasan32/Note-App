package com.noteApp.service;

import com.noteApp.dto.LoginRequestDto;
import com.noteApp.dto.LoginResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.exception.InvalidCredentialsException;
import com.noteApp.exception.UserAlreadyExistsException;
import com.noteApp.model.User;
import com.noteApp.repository.UserRepository;
import com.noteApp.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private SignupRequestDto signupRequest;
    private LoginRequestDto loginRequest;

    @BeforeEach
    void setUp() {
        testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );

        signupRequest = new SignupRequestDto(
                "Sakib",
                "sakib123"
        );

        loginRequest = new LoginRequestDto(
                "Sakib",
                "sakib123"
        );
    }

    @Test
    void signup_shouldCreateAndReturnUser_whenUsernameIsNotAvailable() {
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("sakib123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        SignupResponseDto result = userService.signup(signupRequest, "USER");

        assertNotNull(result);
        assertEquals(testUser.getUsername(), result.getUsername());
        assertEquals(testUser.getRole(), result.getRole());

        verify(passwordEncoder).encode("sakib123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void signup_shouldThrowUserAlreadyExistsException_whenUsernameAlreadyExists() {
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.of(testUser));

        Exception exception = assertThrows(UserAlreadyExistsException.class, () -> {
            userService.signup(signupRequest, "USER");
        });

        assertTrue(exception.getMessage().contains("User already exists with username: Sakib"));

        verify(userRepository, times(0)).save(any(User.class));
    }

    @Test
    void signup_shouldEncodePassword_beforeSaving() {
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("sakib123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertEquals("encodedPassword", savedUser.getPassword());
            assertNotEquals("sakib123", savedUser.getPassword());
            return testUser;
        });
        userService.signup(signupRequest, "USER");
    }

    @Test
    void signup_shouldAssignRole_correctly() {
        User adminUser = new User(2L, "admin", "encodedPassword", "ADMIN");

        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(adminUser);

        signupRequest.setUsername("admin");

        SignupResponseDto result = userService.signup(signupRequest, "ADMIN");

        assertEquals("ADMIN", result.getRole());
    }


    @Test
    void login_shouldReturnTokenAndUserInfo_whenCredentialsValid() {
        Authentication auth = mock(Authentication.class);

        when(auth.getName()).thenReturn("Sakib");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.of(testUser));
        when(jwtService.generateAccessToken(testUser)).thenReturn("mock.jwt.token");

        LoginResponseDto result = userService.login(loginRequest);

        assertNotNull(result);
        assertEquals("mock.jwt.token", result.getJwt());
        assertEquals("Sakib", result.getUsername());
        assertEquals("USER", result.getRole());
    }

    @Test
    void login_shouldThrowBadCredentialsException_whenCredentialsInvalid() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(InvalidCredentialsException.class, () -> {
            userService.login(loginRequest);
        });

        verify(jwtService, times(0)).generateAccessToken(any(User.class));
    }

    @Test
    void login_shouldThrowRuntimeException_whenUserNotFoundAfterAuth() {
        Authentication auth = mock(Authentication.class);

        when(auth.getName()).thenReturn("no user");
        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(userRepository.findByUsername("no user")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            userService.login(loginRequest);
        });

        assertTrue(exception.getMessage().contains("User not found"));
        verify(jwtService, times(0)).generateAccessToken(any(User.class));
    }
}
