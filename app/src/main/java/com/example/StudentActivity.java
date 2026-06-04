package com.example;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.model.Course;
import com.example.model.Grade;
import com.example.service.StudentService;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;

public class StudentActivity extends AppCompatActivity {

    private StudentService service;
    private RecyclerView gradeRecyclerView, courseRecyclerView;
    private GradeAdapter gradeAdapter;
    private CourseAdapter courseAdapter;
    private List<Grade> gradeList = new ArrayList<>();
    private List<Course> courseList = new ArrayList<>();
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        service = new StudentService();
        
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            studentId = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        } else {
            studentId = "steve@test.com";
        }

        gradeRecyclerView = findViewById(R.id.gradeRecyclerView);
        courseRecyclerView = findViewById(R.id.courseRecyclerView);

        gradeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        courseRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        gradeAdapter = new GradeAdapter(gradeList);
        gradeRecyclerView.setAdapter(gradeAdapter);

        courseAdapter = new CourseAdapter(courseList, courseId -> {
            service.enrollInCourse(studentId, courseId);
            Toast.makeText(this, "Matrícula realizada!", Toast.LENGTH_SHORT).show();
        });
        courseRecyclerView.setAdapter(courseAdapter);

        loadGrades();
        loadCourses();
    }

    private void loadGrades() {
        service.fetchMyGrades(studentId, new StudentService.DataFetchCallback<Grade>() {
            @Override
            public void onSuccess(List<Grade> grades) {
                gradeList.clear();
                gradeList.addAll(grades);
                gradeAdapter.notifyDataSetChanged();
                Log.d("StudentActivity", "Notas carregadas: " + grades.size());
            }

            @Override
            public void onError(String error) {
                Toast.makeText(StudentActivity.this, "Erro: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCourses() {
        service.fetchAvailableCourses(new StudentService.DataFetchCallback<Course>() {
            @Override
            public void onSuccess(List<Course> courses) {
                courseList.clear();
                courseList.addAll(courses);
                courseAdapter.notifyDataSetChanged();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(StudentActivity.this, "Erro: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
