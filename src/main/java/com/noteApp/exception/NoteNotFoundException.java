package com.noteApp.exception;

public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(Long id) {
        super("Note not found with id: " + id);
    }

    public NoteNotFoundException(Long id, String username) {
        super("Note not found with id: " + id + " for user: " + username);
    }
}
