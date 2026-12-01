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
import com.example.bustransport.utils.ValidationUtils;

/**
 * SignupActivity — registration screen for new users.
 * Validates all fields, hashes the password, stores credentials, then auto-logs in.
 */
public class SignupActivity extends AppCompatActivity {

    private EditText etFullName, etEmail, etPassword, etConfirmPassword;
    private Button btnSignup;
    private TextView tvGoLogin;

    private UserRepository userRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        userRepository = new UserRepository(this);
        sessionManager = new SessionManager(this);

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        etFullName        = findViewById(R.id.etFullName);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignup         = findViewById(R.id.btnSignup);
        tvGoLogin         = findViewById(R.id.tvGoLogin);
    }

    private void setupListeners() {
        btnSignup.setOnClickListener(v -> attemptSignup());
        tvGoLogin.setOnClickListener(v -> finish()); // back to Login
    }

    private void attemptSignup() {
        String fullName = etFullName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm  = etConfirmPassword.getText().toString();

        // Validate name
        if (TextUtils.isEmpty(fullName) || fullName.length() < 2) {
            etFullName.setError("Enter your full name"); etFullName.requestFocus(); return;
        }
        // Validate email
        if (TextUtils.isEmpty(email) || !ValidationUtils.isValidEmail(email)) {
            etEmail.setError("Enter a valid email"); etEmail.requestFocus(); return;
        }
        // Validate password
        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Min. 6 characters"); etPassword.requestFocus(); return;
        }
        // Validate confirm
        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match"); etConfirmPassword.requestFocus(); return;
        }

        // Register user (password gets SHA-256 hashed inside UserRepository)
        boolean success = userRepository.registerUser(email, fullName, password);
        if (!success) {
            Toast.makeText(this, "An account with this email already exists.", Toast.LENGTH_LONG).show();
            return;
        }

        // Starting balance for new users is 240.000 TND
        float initialBalance = 240.000f;

        // Auto-login
        sessionManager.createLoginSession(email, fullName, initialBalance);
        Toast.makeText(this, "Welcome aboard, " + fullName + "!", Toast.LENGTH_SHORT).show();

        Intent i = new Intent(this, DashboardActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
