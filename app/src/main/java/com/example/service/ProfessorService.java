package com.example.service;

import com.example.model.Course;
import com.example.model.Grade;
import com.example.model.Student;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProfessorService {
    private FirebaseFirestore db;

    public ProfessorService() {
        db = FirebaseFirestore.getInstance();
    }

    public interface OnActionListener {
        void onSuccess();
        void onFailure(String error);
    }

    public interface DataCallback<T> {
        void onSuccess(List<T> data);
        void onError(String error);
    }

    public void fetchAllStudents(DataCallback<Student> callback) {
        db.collection("users")
            .whereEqualTo("role", "STUDENT")
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    callback.onError(error.getMessage());
                    return;
                }
                List<Student> students = new ArrayList<>();
                if (value != null) {
                    for (QueryDocumentSnapshot doc : value) {
                        String id = doc.getString("id");
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        students.add(new Student(id, name, email, ""));
                    }
                }
                callback.onSuccess(students);
            });
    }

    public void fetchAllCourses(DataCallback<Course> callback) {
        db.collection("courses")
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    callback.onError(error.getMessage());
                    return;
                }
                List<Course> courses = new ArrayList<>();
                if (value != null) {
                    for (QueryDocumentSnapshot doc : value) {
                        Course course = doc.toObject(Course.class);
                        courses.add(course);
                    }
                }
                callback.onSuccess(courses);
            });
    }

    public void addGrade(String studentEmail, String courseName, double value, OnActionListener listener) {
        Grade grade = new Grade(studentEmail, courseName, value);
        db.collection("grades").add(grade)
            .addOnSuccessListener(documentReference -> listener.onSuccess())
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }

    public void createCourse(String name, String professorId, OnActionListener listener) {
        String courseId = UUID.randomUUID().toString();
        Course course = new Course(courseId, name, professorId);
        db.collection("courses").document(courseId).set(course)
            .addOnSuccessListener(aVoid -> listener.onSuccess())
            .addOnFailureListener(e -> listener.onFailure(e.getMessage()));
    }
}
