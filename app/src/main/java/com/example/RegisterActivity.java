package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText courseCodeInput;
    private TextInputEditText studentIdInput;
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;

    private MaterialButton registerButton;
    private TextView loginText;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Campos
        courseCodeInput = findViewById(R.id.courseCodeInput);
        studentIdInput = findViewById(R.id.studentIdInput);
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);

        // Botões
        registerButton = findViewById(R.id.registerButton);
        loginText = findViewById(R.id.loginText);

        registerButton.setOnClickListener(v -> registerUser());

        loginText.setOnClickListener(v -> {
            finish();
        });
    }

    private void registerUser() {

        String courseCode =
                courseCodeInput.getText().toString().trim();

        String studentNumber =
                studentIdInput.getText().toString().trim();

        String name =
                nameInput.getText().toString().trim();

        String email =
                emailInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString().trim();

        // Validações

        if (courseCode.isEmpty()) {
            courseCodeInput.setError("Informe o código do curso");
            courseCodeInput.requestFocus();
            return;
        }

        if (studentNumber.isEmpty()) {
            studentIdInput.setError("Informe a matrícula");
            studentIdInput.requestFocus();
            return;
        }

        if (name.isEmpty()) {
            nameInput.setError("Informe seu nome");
            nameInput.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            emailInput.setError("Informe seu e-mail");
            emailInput.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("E-mail inválido");
            emailInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("Informe uma senha");
            passwordInput.requestFocus();
            return;
        }

        if (password.length() < 6) {
            passwordInput.setError(
                    "A senha deve possuir ao menos 6 caracteres");
            passwordInput.requestFocus();
            return;
        }

        registerButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser =
                                mAuth.getCurrentUser();

                        saveUserData(
                                firebaseUser,
                                courseCode,
                                studentNumber,
                                name,
                                email
                        );

                    } else {

                        registerButton.setEnabled(true);

                        Toast.makeText(
                                RegisterActivity.this,
                                "Erro: " +
                                        task.getException().getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }

                });
    }

    private void saveUserData(
            FirebaseUser firebaseUser,
            String courseCode,
            String studentNumber,
            String name,
            String email
    ) {

        if (firebaseUser == null) {
            return;
        }

        String uid = firebaseUser.getUid();

        Map<String, Object> userMap = new HashMap<>();

        userMap.put("id", uid);
        userMap.put("courseCode", courseCode);
        userMap.put("studentNumber", studentNumber);
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("role", "STUDENT");

        db.collection("users")
                .document(uid)
                .set(userMap)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(
                            RegisterActivity.this,
                            "Cadastro realizado com sucesso!",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent =
                            new Intent(RegisterActivity.this,
                                    LoginActivity.class);

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP);

                    startActivity(intent);

                    finish();
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            RegisterActivity.this,
                            "Erro ao salvar dados: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();

                    registerButton.setEnabled(true);
                });
    }
}