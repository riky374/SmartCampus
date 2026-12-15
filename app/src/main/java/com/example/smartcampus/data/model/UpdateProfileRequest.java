package com.example.smartcampus.data.model;

public class UpdateProfileRequest {
    public final String name;
    public final String major;
    public final String faculty;
    public final String phone;
    public final String avatarUrl;

    public UpdateProfileRequest(String name, String major, String faculty, String phone, String avatarUrl) {
        this.name = name;
        this.major = major;
        this.faculty = faculty;
        this.phone = phone;
        this.avatarUrl = avatarUrl;
    }
}
