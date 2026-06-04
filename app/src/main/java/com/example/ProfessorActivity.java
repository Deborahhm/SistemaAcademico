package com.example;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.model.Course;
import com.example.model.Grade;
import com.example.model.Student;
import com.example.service.ProfessorService;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class ProfessorActivity extends AppCompatActivity {

    private ProfessorService service;
    private RecyclerView recyclerView;
    private StudentAdapter adapter;
    private TextInputEditText courseInput;
    private Button btnCreateCourse;
    private Spinner courseSpinner;
    private List<Student> studentList = new ArrayList<>();
    private List<Course> courseList = new ArrayList<>();
    private String selectedCourseName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_professor);

        service = new ProfessorService();

        courseInput = findViewById(R.id.courseNameInput);
        btnCreateCourse = findViewById(R.id.btnCreateCourse);
        recyclerView = findViewById(R.id.studentRecyclerView);
        courseSpinner = findViewById(R.id.courseSpinner);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new StudentAdapter(studentList, (studentEmail, grade) -> {
            if (selectedCourseName.isEmpty()) {
                Toast.makeText(this, "Selecione uma disciplina na lista acima", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Salvando nota...", Toast.LENGTH_SHORT).show();
            service.addGrade(studentEmail, selectedCourseName, grade, new ProfessorService.OnActionListener() {
                @Override
                public void onSuccess() {
                    Toast.makeText(ProfessorActivity.this, "Nota " + grade + " salva em " + selectedCourseName, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(String error) {
                    Toast.makeText(ProfessorActivity.this, "Erro: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });
        recyclerView.setAdapter(adapter);

        fetchStudents();
        fetchCourses();

        btnCreateCourse.setOnClickListener(v -> {
            String courseName = courseInput.getText().toString().trim();
            if (!courseName.isEmpty()) {
                service.createCourse(courseName, "prof_xavier", new ProfessorService.OnActionListener() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(ProfessorActivity.this, "Disciplina '" + courseName + "' criada!", Toast.LENGTH_SHORT).show();
                        courseInput.setText("");
                    }
                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(ProfessorActivity.this, "Erro: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void fetchStudents() {
        service.fetchAllStudents(new ProfessorService.DataCallback<Student>() {
            @Override
            public void onSuccess(List<Student> data) {
                studentList.clear();
                studentList.addAll(data);
                adapter.notifyDataSetChanged();
            }
            @Override
            public void onError(String error) {
                Log.e("ProfessorActivity", error);
            }
        });
    }

    private void fetchCourses() {
        service.fetchAllCourses(new ProfessorService.DataCallback<Course>() {
            @Override
            public void onSuccess(List<Course> data) {
                courseList.clear();
                courseList.addAll(data);
                
                List<String> names = new ArrayList<>();
                names.add("-- Selecione uma Disciplina --");
                for (Course c : data) names.add(c.getName());

                ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(ProfessorActivity.this, 
                        android.R.layout.simple_spinner_item, names);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                courseSpinner.setAdapter(spinnerAdapter);

                courseSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (position > 0) {
                            selectedCourseName = names.get(position);
                        } else {
                            selectedCourseName = "";
                        }
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }
            @Override
            public void onError(String error) {
                Log.e("ProfessorActivity", error);
            }
        });
    }
}
