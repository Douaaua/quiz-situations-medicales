package com.example.quizsituationsmdicales_moghazi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class ScoresActivity extends AppCompatActivity {

    private RecyclerView rvScores;
    private ScoresAdapter adapter;
    private List<Score> scoreList;
    private ProgressBar pbScores;
    private TextView tvEmptyScores;
    private MaterialButton btnBackScores;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scores);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvScores = findViewById(R.id.rvScores);
        pbScores = findViewById(R.id.pbScores);
        tvEmptyScores = findViewById(R.id.tvEmptyScores);
        btnBackScores = findViewById(R.id.btnBackScores);

        rvScores.setLayoutManager(new LinearLayoutManager(this));
        scoreList = new ArrayList<>();
        adapter = new ScoresAdapter(scoreList);
        rvScores.setAdapter(adapter);

        btnBackScores.setOnClickListener(v -> {
            // Retour à l'accueil
            finish();
        });

        loadScores();
    }

    private void loadScores() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        pbScores.setVisibility(View.VISIBLE);

        db.collection("scores")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    pbScores.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        scoreList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Score score = document.toObject(Score.class);
                            scoreList.add(score);
                        }
                        adapter.notifyDataSetChanged();

                        if (scoreList.isEmpty()) {
                            tvEmptyScores.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyScores.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(ScoresActivity.this, "Erreur lors du chargement des scores", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
