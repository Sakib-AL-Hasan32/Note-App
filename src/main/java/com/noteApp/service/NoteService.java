package com.noteApp.service;

import com.noteApp.dto.NoteRequestDto;
import com.noteApp.exception.*;
import com.noteApp.model.Note;
import com.noteApp.model.User;
import com.noteApp.repository.NoteRepository;
import com.noteApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    public Note createNote(NoteRequestDto request, String username) {

        User owner = userRepository.findByUsername(username).orElseThrow(()-> new UserNotFoundException(username));

        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setOwnerUsername(owner.getUsername());

        try{
            return noteRepository.save(note);
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to create note. ",  e);
        }

    }

    public List<Note> getUserNotes (String username) {
        try {
            List<Note> notes = noteRepository.findByOwnerUsername(username);
            if (notes.isEmpty()) {
                throw new ResourceNotFoundException("No notes found for user: " + username);
            }
            return notes;
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to retrieve notes", e);
        }
    }

    public Note getNoteByIdAndUser (Long id, String username) {

        return noteRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(()-> new NoteNotFoundException(id, username));
    }

    public Note updateNote(Long id, String username, NoteRequestDto request) {

        Note note = noteRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new NoteNotFoundException(id, username));

        if (!note.getOwnerUsername().equals(username)) {
            throw new NoteAccessDeniedException(id, username);
        }

        note.setTitle(request.getTitle());
        note.setContent(request.getContent());

        try {
            return noteRepository.save(note);
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to update note. ", e);
        }
    }

    public void deleteNote(Long id, String username) {
        Note note = noteRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(()->new NoteNotFoundException(id, username));
        try {
            noteRepository.delete(note);
        } catch (DataAccessException e) {
            throw new DatabaseOperationException("Failed to delete note. ", e);
        }

    }
}
