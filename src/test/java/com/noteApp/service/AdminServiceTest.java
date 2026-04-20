package com.noteApp.service;

import com.noteApp.dto.AdminNoteResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.exception.NoteNotFoundException;
import com.noteApp.exception.ResourceNotFoundException;
import com.noteApp.exception.UserAlreadyExistsException;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminServiceTest {
    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    private Note testNote;

    @BeforeEach
    void setUp() {
        testNote = new Note(
                1L,
                "Test Note",
                "This is a testing note",
                "Sakib"
        );
    }

    @Test
    void getAllNotes_shouldReturnAdminDtoList() {
        Note testNote2 = new Note(
                2L,
                "Test Note 2",
                "This is test note 2",
                "Hasan"
        );

        when(noteRepository.findAll()).thenReturn(List.of(testNote, testNote2));

        List<AdminNoteResponseDto> result = adminService.getAllNotes();

        assertEquals(2, result.size());
        assertEquals(testNote.getTitle(), result.getFirst().getTitle());
        assertEquals(testNote.getOwnerUsername(), result.getFirst().getOwnerUsername());
        assertEquals(testNote2.getTitle(), result.get(1).getTitle());
        assertEquals(testNote2.getOwnerUsername(), result.get(1).getOwnerUsername());

        verify(noteRepository).findAll();
        verify(noteRepository, times(1)).findAll();
    }

    @Test
    void getAllNotes_shouldThrowResourceNotFoundException_whenNoNotesFound() {
        when(noteRepository.findAll()).thenReturn(List.of());

        Exception exception = assertThrows(ResourceNotFoundException.class, () -> {
            adminService.getAllNotes();
        });

        assertTrue(exception.getMessage().contains("No notes found in the system"));

        verify(noteRepository).findAll();
        verify(noteRepository, times(1)).findAll();
    }

    @Test
    void deleteNoteByAdmin_shouldDeleteNote_whenNoteExist() {
        when(noteRepository.existsById(1L)).thenReturn(true);

        adminService.deleteNoteByAdmin(1L);

        verify(noteRepository).existsById(1L);
        verify(noteRepository, times(1)).existsById(1L);
    }

    @Test
    void deleteNoteByAdmin_shouldNoteNotFoundException_whenNoteNotFound() {
        when(noteRepository.existsById(1L)).thenReturn(false);

        Exception exception = assertThrows(NoteNotFoundException.class, () -> {
            adminService.deleteNoteByAdmin(1L);
        });

        assertTrue(exception.getMessage().contains("Note not found with id: 1"));

        verify(noteRepository).existsById(1L);
        verify(noteRepository, times(1)).existsById(1L);
    }

    @Test
    void addUser_shouldCreateAndReturnUser_whenUsernameIsNull () {
        User testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );
        SignupRequestDto signupRequest = new SignupRequestDto(
                "Sakib",
                "sakib123"
        );
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("sakib123")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        SignupResponseDto result = adminService.addUser(signupRequest, "USER");

        assertNotNull(result);
        assertEquals(testUser.getId(), result.getId());
        assertEquals(testUser.getUsername(), result.getUsername());
        assertEquals(testUser.getRole(), result.getRole());

        verify(userRepository).findByUsername("Sakib");
        verify(userRepository, times(1)).findByUsername("Sakib");
        verify(passwordEncoder).encode("sakib123");
        verify(passwordEncoder, times(1)).encode("sakib123");
        verify(userRepository).save(any(User.class));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void addUser_shouldThrowUserAlreadyExistsException_whenUserAlreadyExist() {
        User testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );
        SignupRequestDto signupRequest = new SignupRequestDto(
                "Sakib",
                "sakib123"
        );
        when(userRepository.findByUsername("Sakib")).thenReturn(Optional.of(testUser));

        Exception exception = assertThrows(UserAlreadyExistsException.class, () -> adminService.addUser(signupRequest, "USER"));

        assertTrue(exception.getMessage().contains("User already exists with username: Sakib"));

        verify(userRepository).findByUsername("Sakib");
        verify(userRepository, times(1)).findByUsername("Sakib");
    }

    @Test
    void getAllUsers_shouldReturnAllUserList_whenUserListIsNotEmpty() {
        User testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );
        User testUser2 = new User(
                5L,
                "Hasan",
                "encodedPassword",
                "USER"
        );
        SignupRequestDto signupRequest = new SignupRequestDto(
                "Sakib",
                "sakib123"
        );
        when(userRepository.findAll()).thenReturn(List.of(testUser, testUser2));

        List<SignupResponseDto> result = adminService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals(testUser.getId(), result.getFirst().getId());
        assertEquals(testUser.getUsername(), result.getFirst().getUsername());
        assertEquals(testUser.getRole(), result.getFirst().getRole());

        assertEquals(testUser2.getId(), result.get(1).getId());
        assertEquals(testUser2.getUsername(), result.get(1).getUsername());
        assertEquals(testUser2.getRole(), result.get(1).getRole());

        verify(userRepository).findAll();
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void getAllUsers_shouldThrowResourceNotFoundException_whenUserListIsEmpty() {
        when(userRepository.findAll()).thenReturn(List.of());

        Exception exception = assertThrows(ResourceNotFoundException.class, () -> adminService.getAllUsers());

        assertTrue(exception.getMessage().contains("No users available."));

        verify(userRepository).findAll();
        verify(userRepository, times(1)).findAll();
    }

    @Test
    void deleteUser_shouldDeleteUserFromDatabase_whenUserExist() {
        User testUser = new User(
                1L,
                "Sakib",
                "encodedPassword",
                "USER"
        );
        when(userRepository.existsById(1L)).thenReturn(true);

        adminService.deleteUser(1L);

        verify(userRepository).existsById(1L);
        verify(userRepository, times(1)).existsById(1L);
    }

    @Test
    void deleteUser_shouldThrowUserNotFoundException_whenUserNotExist() {
        when(userRepository.existsById(1L)).thenReturn(false);

        Exception exception = assertThrows(UserNotFoundException.class, () -> adminService.deleteUser(1L));

        assertTrue(exception.getMessage().contains("User not found with id: 1"));

        verify(userRepository).existsById(1L);
        verify(userRepository, times(1)).existsById(1L);
    }
}