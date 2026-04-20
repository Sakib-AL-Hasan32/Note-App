package com.noteApp.exception;

public class NoteAccessDeniedException extends RuntimeException {
    public NoteAccessDeniedException(String message) {
        super(message);
    }

    public NoteAccessDeniedException(Long noteId, String username) {
        super("User '" + username + "' does not have permission to access note with id: " + noteId);
    }
}
