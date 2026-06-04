package com.example;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.model.User;
import com.example.model.Role;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.example.repository.DataRepository;
import com.google.android.material.textfield.TextInputEditText;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;
    private TextInputEditText emailInput, passwordInput;
    private Button loginButton;
    private SignInButton googleSignInButton;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private FirebaseFirestore db;
    private DataRepository repository;
    private TextView registerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        repository = DataRepository.getInstance();

        // PEGAR O TOKEN DO FCM PARA NOTIFICAÇÕES
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w("FCM_TOKEN", "Falha ao pegar o token", task.getException());
                    return;
                }
                String token = task.getResult();
                Log.d("FCM_TOKEN", "Seu Token: " + token);
                // Opcional: mostrar na tela para você copiar
                // Toast.makeText(LoginActivity.this, "Token copiado para o Logcat", Toast.LENGTH_SHORT).show();
            });

        registerText = findViewById(R.id.registerText);

        registerText.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this,
                    RegisterActivity.class);

            startActivity(intent);
        });

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        googleSignInButton = findViewById(R.id.googleSignInButton);

        loginButton.setOnClickListener(v -> loginWithEmail());
        googleSignInButton.setOnClickListener(v -> signInWithGoogle());
    }

    private void loginWithEmail() {
        String email = emailInput.getText().toString();
        String password = passwordInput.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    saveUserToFirestore(firebaseUser);
                    checkUserRoleAndNavigate(email);
                } else {
                    Toast.makeText(this, "Erro: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Google Sign-In falhou", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
            .addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        saveUserToFirestore(user);
                        checkUserRoleAndNavigate(user.getEmail());
                    }
                }
            });
    }

    private void saveUserToFirestore(FirebaseUser firebaseUser) {
        if (firebaseUser != null) {
            String email = firebaseUser.getEmail();
            String uid = firebaseUser.getUid();
            
            User localUser = repository.findByEmail(email);
            Role role = (localUser != null) ? localUser.getRole() : Role.STUDENT;
            
            String name;
            if (email.equals("steve@test.com")) {
                name = "Steve Rogers";
            } else if (firebaseUser.getDisplayName() != null) {
                name = firebaseUser.getDisplayName();
            } else {
                name = "Usuário";
            }

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", uid);
            userMap.put("name", name);
            userMap.put("email", email);
            userMap.put("role", role.name());

            db.collection("users").document(uid).set(userMap);
        }
    }

    private void checkUserRoleAndNavigate(String email) {
        User user = repository.findByEmail(email);
        if (user != null) {
            handleNavigation(user);
        } else {
            handleNavigation(new com.example.model.Student(email, "Novo Aluno", email, ""));
        }
    }

    private void handleNavigation(User user) {
        Intent intent;
        switch (user.getRole()) {
            case PROFESSOR:
                intent = new Intent(this, ProfessorActivity.class);
                startActivity(intent);
                break;
            case STUDENT:
                intent = new Intent(this, PhotoCheckActivity.class);
                startActivity(intent);
                break;
            default:
                Toast.makeText(this, "Acesso não autorizado", Toast.LENGTH_SHORT).show();
        }
    }
}
