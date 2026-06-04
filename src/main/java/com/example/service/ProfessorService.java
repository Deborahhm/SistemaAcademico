package com.example.service;

import com.example.model.Course;
import com.example.model.Grade;
import com.example.model.Student;
import com.example.repository.DataRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ProfessorService {
    private DataRepository repository = DataRepository.getInstance();

    // GET (lista de alunos de um curso específico ou todos)
    public List<Student> getStudents() {
        return repository.getAllStudents();
    }

    // Post (Adicionar nota)
    public void addGrade(String studentId, String courseId, double value) {
        Grade grade = new Grade(studentId, courseId, value);
        repository.addGrade(grade);
    }

    // Post (Cadastrar disciplina)
    public void createCourse(String name, String professorId) {
        Course course = new Course(UUID.randomUUID().toString(), name, professorId);
        repository.addCourse(course);
    }
}
