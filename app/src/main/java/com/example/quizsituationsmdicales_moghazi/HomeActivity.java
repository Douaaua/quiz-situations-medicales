package com.example.quizsituationsmdicales_moghazi;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private TextView welcomeTitle;
    private MaterialButton btnStartQuiz, btnScores, btnChatbot, btnLogout;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        // Sécurité : si l'utilisateur n'est pas connecté, retour au login
        if (user == null) {
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
            return;
        }

        welcomeTitle = findViewById(R.id.welcomeTitle);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
        btnScores = findViewById(R.id.btnScores);
        btnChatbot = findViewById(R.id.btnChatbot);
        btnLogout = findViewById(R.id.btnLogout);

        // Récupération et affichage du nom
        String name = user.getDisplayName();
        if (name == null || name.isEmpty()) {
            name = user.getEmail();
            if (name != null && name.contains("@")) {
                name = name.split("@")[0]; 
            }
        }
        welcomeTitle.setText("Bienvenue,\n" + name + " ! 👋");

        // Action : Commencer le Quiz
        btnStartQuiz.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
        });

        // Action : Voir les scores
        btnScores.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ScoresActivity.class));
        });

        // Action : Ouvrir le Chatbot IA
        btnChatbot.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ChatbotActivity.class));
        });

        // Action : Déconnexion
        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            finish();
        });
    }
}
