package com.noteApp.controller;

import com.noteApp.dto.NoteRequestDto;
import com.noteApp.model.Note;
import com.noteApp.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<Note> createNote (@RequestBody NoteRequestDto request,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        Note response = noteService.createNote(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<Note>> getUserNotes (@AuthenticationPrincipal UserDetails userDetails) {
        List<Note> notes = noteService.getUserNotes(userDetails.getUsername());

        return ResponseEntity.ok(notes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Note> getNoteById (@AuthenticationPrincipal UserDetails userDetails,
                                             @PathVariable Long id) {

        Note response = noteService.getNoteByIdAndUser(id, userDetails.getUsername());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Note> updateNote(@AuthenticationPrincipal UserDetails userDetails,
                                           @PathVariable Long id,
                                           @RequestBody NoteRequestDto request) {
        Note response = noteService.updateNote(id, userDetails.getUsername(), request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNote(@AuthenticationPrincipal UserDetails userDetails,
                                             @PathVariable Long id) {
        noteService.deleteNote(id, userDetails.getUsername());

        return ResponseEntity.ok().body("Note Deleted.");
    }
}
