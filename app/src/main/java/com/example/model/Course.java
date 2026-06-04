package com.example.model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String id;
    private String name;
    private String professorId;
    private List<String> studentIds;

    public Course() {
        this.studentIds = new ArrayList<>();
    }

    public Course(String id, String name, String professorId) {
        this.id = id;
        this.name = name;
        this.professorId = professorId;
        this.studentIds = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getProfessorId() { return professorId; }
    public List<String> getStudentIds() { return studentIds; }
    
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setProfessorId(String professorId) { this.professorId = professorId; }
    public void setStudentIds(List<String> studentIds) { this.studentIds = studentIds; }
}
