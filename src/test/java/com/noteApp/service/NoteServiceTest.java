package com.noteApp.service;

import com.noteApp.dto.NoteRequestDto;
import com.noteApp.exception.ResourceNotFoundException;
import com.noteApp.exception.UserNotFoundException;
import com.noteApp.model.Note;
import com.noteApp.model.User;
import com.noteApp.repository.NoteRepository;
import com.noteApp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteServiceTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private NoteService noteService;

    private User testUser;
    private Note testNote;
    private NoteRequestDto noteRequest;

    @BeforeEach
    void setUp () {
        testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );

        testNote = new Note(
                1L,
                "Test Note",
                "This is a testing note",
                "Sakib"
        );

        noteRequest = new NoteRequestDto(
                testNote.getTitle(),
                testNote.getContent()
        );
    }

    @Test
    void createNote_shouldSaveAndReturnNote_whenUserExist() {
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.of(testUser));
        when(noteRepository.save(any(Note.class))).thenReturn(testNote);

        Note result = noteService.createNote(noteRequest, "Sakib");

        assertNotNull(result);
        assertEquals(testNote.getTitle(), result.getTitle());
        assertEquals(testNote.getContent(), result.getContent());
        assertEquals(testNote.getOwnerUsername(), result.getOwnerUsername());

        verify(userRepository).findByUsername("Sakib");
        verify(userRepository, times(1)).findByUsername("Sakib");
        verify(noteRepository).save(any(Note.class));
        verify(noteRepository, times(1)).save(any(Note.class));
    }

    @Test
    void createNote_shouldThrowRuntimeException_whenUserNotExist() {
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.empty());

        Exception exception = assertThrows(UserNotFoundException.class, () -> {
            noteService.createNote(noteRequest, "Sakib");
        });

        assertTrue(exception.getMessage().contains("User not found with username: Sakib"));

        verify(userRepository).findByUsername("Sakib");
        verify(userRepository, times(1)).findByUsername("Sakib");
    }

    @Test
    void getUserNotes_shouldThrowResourceNotFoundException_whenNoNotesFound() {
        when(noteRepository.findByOwnerUsername("Sakib")).thenReturn(List.of());

        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            noteService.getUserNotes("Sakib");
        });

        assertTrue(exception.getMessage().contains("No notes found for user: Sakib"));

        verify(noteRepository).findByOwnerUsername("Sakib");
        verify(noteRepository, times(1)).findByOwnerUsername("Sakib");
    }

    @Test
    void getNoteByIdAndUser_shouldReturnNote_whenFound() {
        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.of(testNote));

        Note result = noteService.getNoteByIdAndUser(1L, "Sakib");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Sakib", result.getOwnerUsername());

        verify(noteRepository).findByIdAndOwnerUsername(1L, "Sakib");
        verify(noteRepository, times(1)).findByIdAndOwnerUsername(1L, "Sakib");
    }

    @Test
    void getNoteByIdAndUser_shouldThrowRuntimeException_whenNoteNotFound() {
        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            noteService.getNoteByIdAndUser(1L, "Sakib");
        });

        assertTrue(exception.getMessage().contains("Note not found"));

        verify(noteRepository).findByIdAndOwnerUsername(1L, "Sakib");
        verify(noteRepository, times(1)).findByIdAndOwnerUsername(1L, "Sakib");
    }

    @Test
    void updateNote_shouldUpdateAndReturnNote() {
        NoteRequestDto updateRequest = new NoteRequestDto(
                "Updated Title",
                "Updated Content"
        );

        Note updatedNote = new Note(
                1L,
                "Updated Title",
                "Updated Content",
                "Sakib"
        );

        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.of(testNote));
        when(noteRepository.save(any(Note.class))).thenReturn(updatedNote);

        Note result = noteService.updateNote(1L, "Sakib", updateRequest);

        assertNotNull(result);
        assertEquals(updatedNote.getOwnerUsername(), result.getOwnerUsername());
        assertEquals(updatedNote.getTitle(), result.getTitle());
        assertEquals(updatedNote.getContent(), result.getContent());

        verify(noteRepository).findByIdAndOwnerUsername(1L, "Sakib");
        verify(noteRepository, times(1)).findByIdAndOwnerUsername(1L, "Sakib");
    }

    @Test
    void updateNote_shouldThrowRuntimeException_whenNoteNotFound() {
        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            noteService.getNoteByIdAndUser(1L, "Sakib");
        });

        assertTrue(exception.getMessage().contains("Note not found"));

        verify(noteRepository).findByIdAndOwnerUsername(1L, "Sakib");
        verify(noteRepository, times(1)).findByIdAndOwnerUsername(1L, "Sakib");
    }

    @Test
    void deleteNote_shouldDelete_whenOwnerMatches() {
        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.of(testNote));

        noteService.deleteNote(1L, "Sakib");

        verify(noteRepository).delete(testNote);
        verify(noteRepository, times(1)).delete(testNote);
    }

    @Test
    void deleteNote_shouldThrowRuntimeException_whenNoteNotFound() {
        when(noteRepository.findByIdAndOwnerUsername(1L, "Sakib")).thenReturn(Optional.empty());

        Exception exception = assertThrows(RuntimeException.class, () -> {
            noteService.getNoteByIdAndUser(1L, "Sakib");
        });

        assertTrue(exception.getMessage().contains("Note not found"));

        verify(noteRepository).findByIdAndOwnerUsername(1L, "Sakib");
        verify(noteRepository, times(1)).findByIdAndOwnerUsername(1L, "Sakib");
    }
}
