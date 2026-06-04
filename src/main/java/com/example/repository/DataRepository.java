package com.example.repository;

import com.example.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DataRepository {
    private static DataRepository instance;
    private List<User> users = new ArrayList<>();
    private List<Course> courses = new ArrayList<>();
    private List<Grade> grades = new ArrayList<>();

    private DataRepository() {
        // Mock data for testing
        users.add(new Admin("1", "Admin User", "admin@test.com", "admin123"));
        users.add(new Professor("2", "Prof. Xavier", "xavier@test.com", "prof123"));
        users.add(new Student("3", "Steve Rogers", "steve@test.com", "student123"));
    }

    public static synchronized DataRepository getInstance() {
        if (instance == null) {
            instance = new DataRepository();
        }
        return instance;
    }

    // --- User Operations ---
    public void addUser(User user) { users.add(user); }
    public List<Student> getAllStudents() {
        return users.stream()
                .filter(u -> u instanceof Student)
                .map(u -> (Student) u)
                .collect(Collectors.toList());
    }
    public User findByEmail(String email) {
        return users.stream()
                .filter(u -> u.getEmail() != null && u.getEmail().equals(email))
                .findFirst()
                .orElse(null);
    }
    public User authenticate(String email, String password) {
        // In a real app, password should be hashed
        return users.stream()
                .filter(u -> u.getEmail().equals(email) && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    // --- Course Operations ---
    public void addCourse(Course course) { courses.add(course); }
    public List<Course> getAllCourses() { return new ArrayList<>(courses); }
    public Course getCourseById(String id) {
        return courses.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    // --- Grade Operations ---
    public void addGrade(Grade grade) { grades.add(grade); }
    public List<Grade> getGradesByStudentId(String studentId) {
        return grades.stream()
                .filter(g -> g.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }
}
