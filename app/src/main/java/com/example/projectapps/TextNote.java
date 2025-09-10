package com.example.projectapps;

public class TextNote extends Note {
     String textContent;

    public TextNote(String title, String createdDate, User user) {
        super(title, createdDate, user);
    }

    public String getTextContent() {
        return textContent;
    }
    public String gettitle() {
        return title;
    }


    public void setTextContent(String textContent) {
        this.textContent = textContent;
    }

    @Override
    public String display() {
        return "User: " + user.getUser() + ", Student ID: " + user.getStudentId() + "\n" +
                "Title: " + title + "\n" +
                "Content: " + textContent + "\n" +
                "Date: " + createdDate;
    }
}