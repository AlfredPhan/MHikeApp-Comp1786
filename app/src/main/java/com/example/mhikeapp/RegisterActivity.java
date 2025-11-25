package com.example.mhikeapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.mhikeapp.database.DatabaseHelper;
import com.example.mhikeapp.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText editTextUsername;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private Button btnRegister;
    private TextView textViewLogin;

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize
        databaseHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        // Initialize views
        initializeViews();

        // Setup click listeners
        setupClickListeners();
    }

    /**
     * Initialize views
     */
    private void initializeViews() {
        btnBack = findViewById(R.id.btnBack);
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        textViewLogin = findViewById(R.id.textViewLogin);
    }

    /**
     * Setup click listeners
     */
    private void setupClickListeners() {
        // Back button
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Register button
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegister();
            }
        });

        // Login link
        textViewLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * Perform registration
     */
    private void performRegister() {
        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String confirmPassword = editTextConfirmPassword.getText().toString().trim();

        // Validate input
        if (!validateInput(username, email, password, confirmPassword)) {
            return;
        }

        // Check if username already exists
        if (databaseHelper.isUsernameExists(username)) {
            editTextUsername.setError("Username already exists");
            editTextUsername.requestFocus();
            Toast.makeText(this, "Username already taken", Toast.LENGTH_SHORT).show();
            return;
        }

        // Register user
        long userId = databaseHelper.registerUser(username, password, email);

        if (userId != -1) {
            // Registration successful
            Toast.makeText(this, "Registration successful! Please login.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            // Registration failed
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Validate registration input
     */
    private boolean validateInput(String username, String email, String password, String confirmPassword) {
        boolean isValid = true;

        // Clear previous errors
        editTextUsername.setError(null);
        editTextEmail.setError(null);
        editTextPassword.setError(null);
        editTextConfirmPassword.setError(null);

        // Validate username
        if (username.isEmpty()) {
            editTextUsername.setError("Username is required");
            editTextUsername.requestFocus();
            isValid = false;
        } else if (username.length() < 3) {
            editTextUsername.setError("Username must be at least 3 characters");
            editTextUsername.requestFocus();
            isValid = false;
        } else if (!username.matches("[a-zA-Z0-9_]+")) {
            editTextUsername.setError("Username can only contain letters, numbers and underscore");
            editTextUsername.requestFocus();
            isValid = false;
        }

        // Validate email
        if (email.isEmpty()) {
            editTextEmail.setError("Email is required");
            if (isValid) editTextEmail.requestFocus();
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Invalid email format");
            if (isValid) editTextEmail.requestFocus();
            isValid = false;
        }

        // Validate password
        if (password.isEmpty()) {
            editTextPassword.setError("Password is required");
            if (isValid) editTextPassword.requestFocus();
            isValid = false;
        } else if (password.length() < 6) {
            editTextPassword.setError("Password must be at least 6 characters");
            if (isValid) editTextPassword.requestFocus();
            isValid = false;
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            editTextConfirmPassword.setError("Please confirm your password");
            if (isValid) editTextConfirmPassword.requestFocus();
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            editTextConfirmPassword.setError("Passwords do not match");
            if (isValid) editTextConfirmPassword.requestFocus();
            isValid = false;
        }

        if (!isValid) {
            Toast.makeText(this, "Please fix the errors above", Toast.LENGTH_SHORT).show();
        }

        return isValid;
    }
}