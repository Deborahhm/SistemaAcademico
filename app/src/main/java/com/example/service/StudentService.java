package com.example.service;

import com.example.model.Course;
import com.example.model.Grade;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class StudentService {
    private FirebaseFirestore db;

    public interface DataFetchCallback<T> {
        void onSuccess(List<T> data);
        void onError(String error);
    }

    public StudentService() {
        db = FirebaseFirestore.getInstance();
    }

    public void fetchAvailableCourses(DataFetchCallback<Course> callback) {
        db.collection("courses").addSnapshotListener((value, error) -> {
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

    public void enrollInCourse(String studentId, String courseId) {
        db.collection("courses").document(courseId)
            .update("studentIds", FieldValue.arrayUnion(studentId));
    }

    public void fetchMyGrades(String studentId, DataFetchCallback<Grade> callback) {
        db.collection("grades")
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    callback.onError(error.getMessage());
                    return;
                }
                List<Grade> grades = new ArrayList<>();
                if (value != null) {
                    for (QueryDocumentSnapshot doc : value) {
                        Grade grade = doc.toObject(Grade.class);
                        grades.add(grade);
                    }
                }
                callback.onSuccess(grades);
            });
    }
}
