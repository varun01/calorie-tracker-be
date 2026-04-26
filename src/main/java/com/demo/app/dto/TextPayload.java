package com.demo.app.dto;

public class TextPayload {

    private String content;
    private int characterCount;
    private int wordCount;

    public TextPayload(String content) {
        this.content = content;
        this.characterCount = content.length();
        this.wordCount = content.isBlank() ? 0 : content.trim().split("\\s+").length;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getCharacterCount() {
        return characterCount;
    }

    public void setCharacterCount(int characterCount) {
        this.characterCount = characterCount;
    }

    public int getWordCount() {
        return wordCount;
    }

    public void setWordCount(int wordCount) {
        this.wordCount = wordCount;
    }
}
