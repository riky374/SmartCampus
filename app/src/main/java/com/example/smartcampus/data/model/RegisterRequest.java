package com.example.smartcampus.data.model;

public class RegisterRequest {
    public final String name;
    public final String email;
    public final String password;
    public final String nim;
    public final String major;
    public final String faculty;
    public final String phone;

    public RegisterRequest(String name, String email, String password, String nim,
                           String major, String faculty, String phone) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.nim = nim;
        this.major = major;
        this.faculty = faculty;
        this.phone = phone;
    }
}
