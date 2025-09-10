package com.example.projectapps;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class BrowseNoteActivity extends AppCompatActivity {

    EditText editTextSearch;
    Button buttonSearch;
    ProgressBar progressBar;
    TextView textViewResult, showNoteFromAPI, showNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_browse_note);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        editTextSearch = findViewById(R.id.editTextSearch);
        buttonSearch = findViewById(R.id.buttonSearch);
        progressBar = findViewById(R.id.progressBar);
        textViewResult = findViewById(R.id.textViewResult);
        showNoteFromAPI = findViewById(R.id.textView5);
        showNote = findViewById(R.id.textView2);

        // Hide unnecessary views initially
        progressBar.setVisibility(View.GONE);
        textViewResult.setVisibility(View.GONE);

        buttonSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Show progress bar when starting
                progressBar.setVisibility(View.VISIBLE);
                // Clear previous results to avoid confusion
                showNoteFromAPI.setText("");
                textViewResult.setText("");

                // Load data from local Room database on a background thread
                Executors.newSingleThreadExecutor().execute(() -> {
                    List<NoteEntity> entities = AppDatabase.getInstance(BrowseNoteActivity.this).noteDao().getAll();
                    List<Note> notes = new ArrayList<>();
                    for (NoteEntity e : entities) {
                        notes.add(NoteMapper.fromEntity(e));
                    }
                    // Display on UI thread
                    runOnUiThread(() -> {
                        StringBuilder sb = new StringBuilder();
                        for (Note n : notes) {
                            sb.append(n.display()).append("\n");
                        }
                        showNote.setText(sb.toString());
                    });
                });

                // Fetch data from API using Retrofit
                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl("https://jsonplaceholder.typicode.com/")
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();

                ApiService apiService = retrofit.create(ApiService.class);
                Call<List<TextNote>> call = apiService.getTextNote();

                call.enqueue(new Callback<List<TextNote>>() {
                    @Override
                    public void onResponse(Call<List<TextNote>> call, Response<List<TextNote>> response) {
                        // Hide progress bar on success
                        progressBar.setVisibility(View.GONE);

                        if (!response.isSuccessful()) {
                            // Display a user-friendly error message
                            showNoteFromAPI.setText("Error Code: " + response.code());
                            textViewResult.setVisibility(View.VISIBLE);
                            textViewResult.setText("ไม่พบข้อมูลจาก API");
                            return;
                        }

                        // Display the data if the response is successful
                        List<TextNote> notes = response.body();
                        if (notes != null) {
                            StringBuilder builder = new StringBuilder();
                            for (TextNote n : notes) {
                                // ใช้ Ternary operator เพื่อตรวจสอบค่า null
                                String bodyContent = (n.getTextContent() != null) ? n.getTextContent() : "ไม่มีเนื้อหา";

                                builder.append("Title: ").append(n.gettitle()).append("\n")
                                        .append("Body: ").append(bodyContent).append("\n\n");
                            }
                            showNoteFromAPI.setText(builder.toString());
                            textViewResult.setVisibility(View.GONE); // Hide the "not found" message
                        }
                    }

                    @Override
                    public void onFailure(Call<List<TextNote>> call, Throwable t) {
                        // Hide progress bar on failure
                        progressBar.setVisibility(View.GONE);
                        // Display the error message
                        showNoteFromAPI.setText("Failed to connect to API: " + t.getMessage());
                        textViewResult.setVisibility(View.VISIBLE);
                        textViewResult.setText("ไม่พบข้อมูลจาก API");
                    }
                });
            }
        });
    }
}