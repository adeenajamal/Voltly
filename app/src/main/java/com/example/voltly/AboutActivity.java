
package com.example.voltly;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    private TextView textGithub;

    // Add your repository URL after uploading to GitHub.
    private static final String GITHUB_URL = "https://github.com/adeenajamal/Voltly";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        textGithub = findViewById(R.id.textGithub);

        if (!GITHUB_URL.isEmpty()) {
            textGithub.setText("View GitHub Repository");

            textGithub.setOnClickListener(v -> {
                Intent intent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(GITHUB_URL)
                );
                startActivity(intent);
            });
        } else {
            textGithub.setText(
                    "GitHub Repository — Coming Soon"
            );
        }
    }
}
