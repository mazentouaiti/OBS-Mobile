package com.example.mergeall.views.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mergeall.R;
import com.example.mergeall.controllers.SignUpController;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText fullnameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private Button signupButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.sign_up_activity);

        fullnameEditText = findViewById(R.id.fullname_edit_text);
        emailEditText = findViewById(R.id.signup_email_edit_text);
        passwordEditText = findViewById(R.id.signup_password_edit_text);
        confirmPasswordEditText = findViewById(R.id.confirm_password_edit_text);
        signupButton = findViewById(R.id.signup_button);

        signupButton.setOnClickListener(v -> signUp());

        // Fixed: Use correct ID from your layout
        if (findViewById(R.id.login_redirect_text) != null) {
            findViewById(R.id.login_redirect_text).setOnClickListener(v -> {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }
    }

    private void signUp() {
        String fullName = fullnameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirm = confirmPasswordEditText.getText().toString().trim();

        SignUpController controller = new SignUpController();
        controller.signUp(fullName, email, password, confirm,
                new SignUpController.OnSignUpListener() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            Toast.makeText(SignUpActivity.this,
                                    "Account created! Please log in.",
                                    Toast.LENGTH_SHORT).show();
                            // Go to Login, NOT Profile
                            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            Toast.makeText(SignUpActivity.this, message, Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }
}