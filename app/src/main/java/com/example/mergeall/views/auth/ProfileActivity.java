package com.example.mergeall.views.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.mergeall.R;
import com.example.mergeall.controllers.ProfileController;
import com.example.mergeall.models.Users;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImage;
    private TextInputEditText etName, etEmail;
    private MaterialButton btnUpdateProfile, btnLogout;
    private TextView followersCount, followingCount;
    private FirebaseAuth mAuth;
    private ProfileController profileController;

    // For image upload
    private Uri selectedImageUri;
    private StorageReference storageReference;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile_activity);

        mAuth = FirebaseAuth.getInstance();
        profileController = new ProfileController();
        storageReference = FirebaseStorage.getInstance().getReference("profile_images");

        // Check if user is logged in
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Initialize views
        profileImage = findViewById(R.id.profile_image);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        btnUpdateProfile = findViewById(R.id.btn_save_profile);
        btnLogout = findViewById(R.id.btn_logout);
        followersCount = findViewById(R.id.followers_count);
        followingCount = findViewById(R.id.following_count);

        // Enable editing
        etName.setEnabled(true);
        etEmail.setEnabled(true);
        btnUpdateProfile.setEnabled(true);

        // Setup image picker
        setupImagePicker();

        // Load profile from Firestore
        loadProfile();

        // Click profile image to change it
        profileImage.setOnClickListener(v -> openImagePicker());

        // Update profile button
        btnUpdateProfile.setOnClickListener(v -> updateProfile());

        // Logout button
        btnLogout.setOnClickListener(v -> {
            profileController.logout();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        // Display selected image
                        Glide.with(this)
                                .load(selectedImageUri)
                                .circleCrop()
                                .into(profileImage);
                    }
                }
        );
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void loadProfile() {
        profileController.loadProfile(new ProfileController.OnProfileLoadListener() {
            @Override
            public void onProfileLoaded(Users user) {
                runOnUiThread(() -> {
                    etName.setText(user.getFullName());
                    etEmail.setText(user.getEmail());
                    followersCount.setText(String.valueOf(user.getFollowersCount()));
                    followingCount.setText(String.valueOf(user.getFollowingCount()));

                    // Load profile image
                    if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                        Glide.with(ProfileActivity.this)
                                .load(user.getProfileImageUrl())
                                .circleCrop()
                                .placeholder(R.drawable.ic_profile_placeholder)
                                .into(profileImage);
                    }
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(ProfileActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void updateProfile() {
        String fullName = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (fullName.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpdateProfile.setEnabled(false);
        btnUpdateProfile.setText("Updating...");

        // If image was selected, upload it first
        if (selectedImageUri != null) {
            uploadImageAndUpdateProfile(fullName, email);
        } else {
            // No new image, just update text fields
            updateProfileData(fullName, email, null);
        }
    }

    private void uploadImageAndUpdateProfile(String fullName, String email) {
        String fileName = "profile_" + mAuth.getCurrentUser().getUid() + "_" + UUID.randomUUID().toString() + ".jpg";
        StorageReference fileReference = storageReference.child(fileName);

        fileReference.putFile(selectedImageUri)
                .addOnSuccessListener(taskSnapshot -> {
                    fileReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        String imageUrl = uri.toString();
                        updateProfileData(fullName, email, imageUrl);
                    });
                })
                .addOnFailureListener(e -> {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Failed to upload image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        btnUpdateProfile.setEnabled(true);
                        btnUpdateProfile.setText("Modifier");
                    });
                });
    }

    private void updateProfileData(String fullName, String email, String imageUrl) {
        profileController.updateProfile(fullName, email, imageUrl, new ProfileController.OnProfileUpdateListener() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    Toast.makeText(ProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
                    btnUpdateProfile.setEnabled(true);
                    btnUpdateProfile.setText("Modifier");
                    selectedImageUri = null; // Reset after successful upload
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    Toast.makeText(ProfileActivity.this, "Update failed: " + message, Toast.LENGTH_SHORT).show();
                    btnUpdateProfile.setEnabled(true);
                    btnUpdateProfile.setText("Modifier");
                });
            }
        });
    }
}