package com.noteApp.controller;

import com.noteApp.dto.AdminNoteResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/notes")
    public ResponseEntity<List<AdminNoteResponseDto>> getAllNotes() {
        List<AdminNoteResponseDto> notes = adminService.getAllNotes();
        return ResponseEntity.ok(notes);
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<String> deleteNote(@PathVariable Long id) {
        adminService.deleteNoteByAdmin(id);
        return ResponseEntity.ok("Note Deleted By Admin.");
    }

    @PostMapping("/add-user")
    public ResponseEntity<SignupResponseDto> addUser (@RequestBody SignupRequestDto request) {
        SignupResponseDto user = adminService.addUser(request, "USER");
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping("/all-user")
    public ResponseEntity<List<SignupResponseDto>> getAllUsers () {
        List<SignupResponseDto> allUsers = adminService.getAllUsers();
        return ResponseEntity.ok(allUsers);
    }

    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok("User Deleted By Admin.");
    }
}
