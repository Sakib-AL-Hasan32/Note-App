package com.noteApp.dto;

public class AdminNoteResponseDto {
    private Long id;
    private String title;
    private String ownerUsername;

    public AdminNoteResponseDto(Long id, String title, String ownerUsername) {
        this.id = id;
        this.title = title;
        this.ownerUsername = ownerUsername;
    }

    public AdminNoteResponseDto() {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }
}
