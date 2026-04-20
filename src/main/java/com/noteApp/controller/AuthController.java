package com.noteApp.controller;

import com.noteApp.dto.LoginRequestDto;
import com.noteApp.dto.LoginResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;

    @PostMapping("/register/user")
    public ResponseEntity<SignupResponseDto> signup(@RequestBody SignupRequestDto request) {
        SignupResponseDto user = userService.signup(request, "USER");
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/register/admin")
    public ResponseEntity<SignupResponseDto> registerAdmin(@RequestBody SignupRequestDto request) {
        SignupResponseDto user = userService.signup(request, "ADMIN");
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login/user")
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request) {
        LoginResponseDto user = userService.login(request);
        return ResponseEntity.ok(user);
    }
}
