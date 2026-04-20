package com.noteApp.dto;

public class NoteRequestDto {
    private String title;
    private String content;

    public NoteRequestDto(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public NoteRequestDto() {

    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
