package com.example.service;

import com.example.model.Course;
import com.example.model.Grade;
import com.example.repository.DataRepository;
import java.util.List;

public class StudentService {
    private DataRepository repository = DataRepository.getInstance();

    // GET VER DISCIPLINAS
    public List<Course> getAvailableCourses() {
        return repository.getAllCourses();
    }

    // POST Escolher Disciplina
    public void enrollInCourse(String studentId, String courseId) {
        Course course = repository.getCourseById(courseId);
        if (course != null) {
            course.getStudentIds().add(studentId);
        }
    }

    // GET (Visualizar nota)
    public List<Grade> getMyGrades(String studentId) {
        return repository.getGradesByStudentId(studentId);
    }
}
