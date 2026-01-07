package com.example.mergeall.views.main;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.mergeall.R;

public class CreateContentActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // For now, just show a toast and finish
        Toast.makeText(this, "OBS/Create Content feature coming soon!", Toast.LENGTH_LONG).show();
        finish();

        // TODO: Implement OBS integration and content creation UI
    }
}