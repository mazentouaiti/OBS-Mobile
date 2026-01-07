package com.example.mergeall.controllers;

import com.example.mergeall.models.Users;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileController {
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Charge le profil utilisateur connecté. */
    public void loadProfile(OnProfileLoadListener listener) {
        String uid = mAuth.getUid();
        if (uid == null) {
            listener.onError("Non connecté.");
            return;
        }

        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            Users user = document.toObject(Users.class);
                            if (user != null) {
                                listener.onProfileLoaded(user);
                            } else {
                                listener.onError("Données du profil invalides.");
                            }
                        } else {
                            listener.onError("Profil introuvable.");
                        }
                    } else {
                        listener.onError("Erreur réseau ou accès refusé.");
                    }
                });
    }

    /** Met à jour nom, email et photo de profil dans Firestore. */
    public void updateProfile(String fullName, String email, String profileImageUrl, OnProfileUpdateListener listener) {
        String uid = mAuth.getUid();
        if (uid == null) {
            listener.onError("Non connecté.");
            return;
        }
        if (fullName == null || fullName.trim().isEmpty() ||
                email == null || email.trim().isEmpty()) {
            listener.onError("Nom et email requis.");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", fullName.trim());
        updates.put("email", email.trim());

        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            updates.put("profileImageUrl", profileImageUrl);
        }

        db.collection("users").document(uid)
                .update(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess();
                    } else {
                        listener.onError("Échec mise à jour.");
                    }
                });
    }

    /** Met à jour le mot de passe via Firebase Auth. */
    public void updatePassword(String newPassword, OnPasswordUpdateListener listener) {
        if (newPassword == null || newPassword.length() < 6) {
            listener.onError("Mot de passe ≥ 6 caractères.");
            return;
        }

        com.google.firebase.auth.FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            listener.onError("Utilisateur non connecté.");
            return;
        }

        currentUser.updatePassword(newPassword)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listener.onSuccess();
                    } else {
                        listener.onError("Échec changement mot de passe.");
                    }
                });
    }

    /** Déconnecte l'utilisateur (Auth + Navigation). */
    public void logout() {
        mAuth.signOut();
    }

    // Callbacks
    public interface OnProfileLoadListener {
        void onProfileLoaded(Users user);
        void onError(String message);
    }

    public interface OnProfileUpdateListener {
        void onSuccess();
        void onError(String message);
    }

    public interface OnPasswordUpdateListener {
        void onSuccess();
        void onError(String message);
    }
}