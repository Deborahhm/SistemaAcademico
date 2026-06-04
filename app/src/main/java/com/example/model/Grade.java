package com.example.model;

public class Grade {
    private String studentId;
    private String courseId;
    private double value;

    public Grade() {
    }

    public Grade(String studentId, String courseId, double value) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.value = value;
    }

    public String getStudentId() { return studentId; }
    public String getCourseId() { return courseId; }
    public double getValue() { return value; }
    
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public void setValue(double value) { this.value = value; }
}
