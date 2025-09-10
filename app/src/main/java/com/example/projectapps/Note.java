package com.example.projectapps;

public class Note {
    String title;
    String createdDate;
    User user;
    String context;

    public Note(String title, String createdDate, User user) {
        this.title = title;
        this.createdDate = createdDate;
        this.user = user;
    }

    // Constructor สำหรับกรณีที่มี context
    public Note(String title, String createdDate, String context, User user) {
        this.title = title;
        this.createdDate = createdDate;
        this.context = context;
        this.user = user;
    }

    // เพิ่ม method สำหรับแสดงผล
    public String display() {
        return "Title: " + title + "\n" +
                "Created Date: " + createdDate + "\n" +
                "User: " + user.getUser();
    }
}