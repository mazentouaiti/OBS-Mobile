package com.example.mergeall.controllers;

import com.example.mergeall.models.Users;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * Manages user registration and Firestore profile creation.
 * - Validates password (min 6 characters, matching).
 * - Creates Firebase Auth account.
 * - Creates Firestore "users/{uid}" document.
 */
public class SignUpController {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    /**
     * Creates an account and user profile.
     * @param fullName Full name
     * @param email Email
     * @param password Password
     * @param confirmPassword Confirmation
     * @param listener UI callback
     */
    public void signUp(String fullName, String email, String password,
                       String confirmPassword, OnSignUpListener listener) {
        // 1. Local validation
        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            listener.onError("All fields are required.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            listener.onError("Passwords do not match.");
            return;
        }
        if (password.length() < 6) {
            listener.onError("Password must be at least 6 characters.");
            return;
        }

        // 2. Create Firebase Auth account
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // 3. Create Firestore profile
                        String uid = mAuth.getCurrentUser().getUid();
                        Users user = new Users(uid, fullName, email);
                        db.collection("users").document(uid).set(user)
                                .addOnCompleteListener(ftask -> {
                                    if (ftask.isSuccessful()) listener.onSuccess();
                                    else listener.onError("Profile creation error.");
                                });
                    } else {
                        listener.onError("Email already in use.");
                    }
                });
    }

    public interface OnSignUpListener {
        void onSuccess();
        void onError(String message);
    }
}