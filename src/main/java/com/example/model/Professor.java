package com.example.model;

public class Professor extends User {
    public Professor(String id, String name, String email, String password) {
        super(id, name, email, password, Role.PROFESSOR);
    }
}
