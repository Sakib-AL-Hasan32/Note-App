package com.noteApp.service;

import com.noteApp.dto.LoginRequestDto;
import com.noteApp.dto.LoginResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.exception.InvalidCredentialsException;
import com.noteApp.exception.UserAlreadyExistsException;
import com.noteApp.exception.UserNotFoundException;
import com.noteApp.model.User;
import com.noteApp.repository.UserRepository;
import com.noteApp.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SignupResponseDto signup (SignupRequestDto signupRequest, String role) {
        User user = userRepository.findByUsername(signupRequest.getUsername()).orElse(null);
        if (user != null) {
            throw new UserAlreadyExistsException(signupRequest.getUsername());
        }

        user = userRepository.save(User.builder()
                .username(signupRequest.getUsername())
                .password(passwordEncoder.encode(signupRequest.getPassword()))
                .role(role)
                .build()
        );
        return new SignupResponseDto(user.getId(), user.getUsername(), user.getRole());
    }

    public LoginResponseDto login (LoginRequestDto loginRequestDto) {
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword())
            );

            String username = authentication.getName();
            User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException(username));

            String JwtToken = jwtService.generateAccessToken(user);
            return new LoginResponseDto(JwtToken, user.getId(), user.getUsername(), user.getRole());

        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException();
        }
    }
}
