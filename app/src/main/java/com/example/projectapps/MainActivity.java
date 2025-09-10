package com.example.projectapps;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button addNoteButton;
    Button browseButton;
    ProgressBar progressBar;
    ImageView logo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        addNoteButton = findViewById(R.id.button);
        browseButton = findViewById(R.id.button2);
        progressBar = findViewById(R.id.progressBar2);
        progressBar.setVisibility(View.GONE);

        logo = findViewById(R.id.imageView);
        logo.setImageResource(R.drawable.note);

        addNoteButton.setOnClickListener(view -> {
            Intent addIntent = new Intent(MainActivity.this, AddNoteActivity.class);
            startActivity(addIntent);
        });

        browseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressBar.setVisibility(View.VISIBLE);

                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);

                        Intent browseIntent = new Intent(getApplicationContext(), BrowseNoteActivity.class);
                        startActivity(browseIntent);
                    });
                }).start();
            }
        });
    }
}