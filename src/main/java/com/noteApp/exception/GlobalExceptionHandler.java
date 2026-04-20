package com.noteApp.exception;

import com.noteApp.dto.CustomErrorResponseDto;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.security.SignatureException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<CustomErrorResponseDto> handleResourceNotFoundException(ResourceNotFoundException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.NOT_FOUND
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<CustomErrorResponseDto> handleUserNotFoundException(UserNotFoundException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.NOT_FOUND
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<CustomErrorResponseDto> handleUserAlreadyExistsException(UserAlreadyExistsException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.CONFLICT
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<CustomErrorResponseDto> handleNoteNotFoundException(NoteNotFoundException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.NOT_FOUND
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(NoteAccessDeniedException.class)
    public ResponseEntity<CustomErrorResponseDto> handleNoteAccessDeniedException(NoteAccessDeniedException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.FORBIDDEN
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<CustomErrorResponseDto> handleInvalidCredentialsException(InvalidCredentialsException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.UNAUTHORIZED
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(DatabaseOperationException.class)
    public ResponseEntity<CustomErrorResponseDto> handleDatabaseOperationException(DatabaseOperationException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<CustomErrorResponseDto> handleUsernameNotFoundException(UsernameNotFoundException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Username not found with username: " + e.getMessage(),
                HttpStatus.NOT_FOUND
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<CustomErrorResponseDto> handleAuthenticationException(AuthenticationException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Authentication failed: " + e.getMessage(),
                HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<CustomErrorResponseDto> handleJwtException(JwtException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Invalid JWT token: " + e.getMessage(),
                HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<CustomErrorResponseDto> handleExpiredJwtException(ExpiredJwtException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "JWT token has expired. Please login again.",
                HttpStatus.UNAUTHORIZED
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<CustomErrorResponseDto> handleSignatureException(SignatureException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Invalid JWT signature",
                HttpStatus.UNAUTHORIZED
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(MalformedJwtException.class)
    public ResponseEntity<CustomErrorResponseDto> handleMalformedJwtException(MalformedJwtException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Malformed JWT token",
                HttpStatus.UNAUTHORIZED
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<CustomErrorResponseDto> handleAccessDeniedException(AccessDeniedException e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "Access denied: Insufficient permission",
                HttpStatus.FORBIDDEN);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CustomErrorResponseDto> handleGenericException(Exception e) {
        CustomErrorResponseDto errorResponse = new CustomErrorResponseDto(
                "An unexpected error occurred: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }
}