package com.example.bustransport.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bustransport.R;
import com.example.bustransport.data.SessionManager;
import com.example.bustransport.data.UserRepository;
import com.example.bustransport.models.User;
import com.example.bustransport.utils.ValidationUtils;

/**
 * LoginActivity — entry screen for returning users.
 * Validates input, verifies credentials (SHA-256 hash match), and creates a session.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoSignup;

    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        // Skip login if session is already active
        if (sessionManager.isLoggedIn()) {
            goToDashboard();
            return;
        }

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);
        tvGoSignup = findViewById(R.id.tvGoSignup);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoSignup.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
    }

    private void attemptLogin() {
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // Validate email
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email is required"); etEmail.requestFocus(); return;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Enter a valid email"); etEmail.requestFocus(); return;
        }
        // Validate password
        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required"); etPassword.requestFocus(); return;
        }
        if (password.length() < 6) {
            etPassword.setError("At least 6 characters"); etPassword.requestFocus(); return;
        }

        // Check credentials
        User user = userRepository.loginUser(email, password);
        if (user == null) {
            Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            etPassword.setText("");
            return;
        }

        sessionManager.createLoginSession(user.getEmail(), user.getFullName(), (float) user.getCardBalance());
        Toast.makeText(this, "Welcome back, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();
        goToDashboard();
    }

    private void goToDashboard() {
        Intent i = new Intent(this, DashboardActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
