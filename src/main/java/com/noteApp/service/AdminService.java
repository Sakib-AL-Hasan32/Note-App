package com.noteApp.service;

import com.noteApp.dto.AdminNoteResponseDto;
import com.noteApp.dto.SignupRequestDto;
import com.noteApp.dto.SignupResponseDto;
import com.noteApp.exception.*;
import com.noteApp.model.Note;
import com.noteApp.model.User;
import com.noteApp.repository.NoteRepository;
import com.noteApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<AdminNoteResponseDto> getAllNotes() {
        try {
            List<Note> notes = noteRepository.findAll();
            if (notes.isEmpty()) {
                throw new ResourceNotFoundException("No notes found in the system");
            }

            List<AdminNoteResponseDto> dtoList = new ArrayList<>();
            for (Note note : notes) {
                AdminNoteResponseDto dto = new AdminNoteResponseDto(
                        note.getId(),
                        note.getTitle(),
                        note.getOwnerUsername()
                );
                dtoList.add(dto);
            }
            return dtoList;
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to retrieve all notes", e);
        }
    }

    public void deleteNoteByAdmin(Long id) {
        if(!noteRepository.existsById(id)) {
            throw new NoteNotFoundException(id);
        }
        try {
            noteRepository.deleteById(id);
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to delete note", e);
        }
    }

    public SignupResponseDto addUser(SignupRequestDto request, String role) {
        User user = userRepository.findByUsername(request.getUsername()).orElse(null);
        if(user != null) {
            throw new UserAlreadyExistsException(request.getUsername());
        }

        user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .build()
        );
        return new SignupResponseDto(user.getId(), user.getUsername(), user.getRole());
    }

    public List<SignupResponseDto> getAllUsers () {
        List<User> users = userRepository.findAll();
        if(users.isEmpty()) {
            throw new ResourceNotFoundException("No users available.");
        }
        List<SignupResponseDto> allUsersDto = new ArrayList<>();
        for (User user : users) {
            SignupResponseDto dto = new SignupResponseDto(
                    user.getId(),
                    user.getUsername(),
                    user.getRole()
            );
            allUsersDto.add(dto);
        }
        return allUsersDto;
    }

    public void deleteUser(Long id) {
        if(!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        try {
            userRepository.deleteById(id);
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to delete user", e);
        }
    }
}