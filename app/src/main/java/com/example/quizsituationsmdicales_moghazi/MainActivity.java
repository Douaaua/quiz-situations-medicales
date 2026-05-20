package com.example.quizsituationsmdicales_moghazi;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    private TextView questionText, scoreText;
    private ImageView questionImage;

    private MaterialButton btn1, btn2, btn3, btn4;
    private MaterialButton btnNext, btnPrevious, btnQuit, hospitalBtn;

    private MaterialCardView questionCard;

    private ArrayList<Question> questions;

    private int currentQuestionIndex = 0;
    private int score = 0;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    // GPS
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // GPS
        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(this);

        // UI
        questionText = findViewById(R.id.questionText);
        scoreText = findViewById(R.id.scoreText);
        questionImage = findViewById(R.id.questionImage);
        questionCard = findViewById(R.id.questionCard);

        btn1 = findViewById(R.id.btn1);
        btn2 = findViewById(R.id.btn2);
        btn3 = findViewById(R.id.btn3);
        btn4 = findViewById(R.id.btn4);

        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);

        btnQuit = findViewById(R.id.btnQuit);
        hospitalBtn = findViewById(R.id.hospitalBtn);

        // Permission GPS
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST);
        }

        setupGame();

        // Réponses
        btn1.setOnClickListener(v -> checkAnswer(btn1, 0));
        btn2.setOnClickListener(v -> checkAnswer(btn2, 1));
        btn3.setOnClickListener(v -> checkAnswer(btn3, 2));
        btn4.setOnClickListener(v -> checkAnswer(btn4, 3));

        // Suivant
        btnNext.setOnClickListener(v -> {

            currentQuestionIndex++;

            if (currentQuestionIndex < questions.size()) {
                showQuestion();
            } else {
                saveScoreAndShowResult();
            }
        });

        // Précédent
        btnPrevious.setOnClickListener(v -> {

            if (currentQuestionIndex > 0) {

                currentQuestionIndex--;

                showQuestion();
            }
        });

        // Quitter
        btnQuit.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            MainActivity.this,
                            HomeActivity.class));

            finish();
        });

        // 🏥 HÔPITAUX PROCHES (Correction : Instantané et Localisé)
        hospitalBtn.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=hospital");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "Google Maps n'est pas installé 🗺️", Toast.LENGTH_SHORT).show();
                Uri webUri = Uri.parse("https://www.google.com/maps/search/hospital");
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            }
        });
    }

    private void loadQuestions() {

        questions = new ArrayList<>();

        questions.add(new Question(
                "Une personne s’évanouit 😵. Que faire ?",
                new String[]{
                        "Donner de l’eau",
                        "Vérifier la respiration",
                        "La secouer fort",
                        "Partir"
                },
                1,
                R.drawable.unepersonnesevanouit));

        questions.add(new Question(
                "Inconscient mais respire 😴. Position ?",
                new String[]{
                        "Sur le dos",
                        "Sur le côté (PLS)",
                        "Assis",
                        "Sur le ventre"
                },
                1,
                R.drawable.inconscientmaisrespire));

        questions.add(new Question(
                "Saignement important 🩸. Geste ?",
                new String[]{
                        "Ignorer",
                        "Appuyer fort sur la plaie",
                        "Nettoyer plus tard",
                        "Mettre du sucre"
                },
                1,
                R.drawable.saignementimportant));

        questions.add(new Question(
                "Une personne s’étouffe 🍏. Action ?",
                new String[]{
                        "Donner de l'eau",
                        "Taper dans le dos",
                        "Allonger la personne",
                        "Ne rien faire"
                },
                1,
                R.drawable.unepersonnesetouffe));

        questions.add(new Question(
                "Brûlure thermique 🔥. Réflexe ?",
                new String[]{
                        "Glace directe",
                        "Beurre ou huile",
                        "Eau tempérée (15 min)",
                        "Souffler dessus"
                },
                2,
                R.drawable.brulurethermique));

        questions.add(new Question(
                "Suspicion d'AVC 🧠 ?",
                new String[]{
                        "Attendre demain",
                        "Donner un sucre",
                        "Appeler le 15 immédiatement",
                        "Faire marcher"
                },
                2,
                R.drawable.suspicionavc));

        questions.add(new Question(
                "Douleur thoracique intense 💔 ?",
                new String[]{
                        "Masser le dos",
                        "Donner à manger",
                        "Appeler les secours",
                        "Prendre un bain"
                },
                2,
                R.drawable.douleurthoraciqueintense));

        questions.add(new Question(
                "Noyade 🏊. Première étape ?",
                new String[]{
                        "Sortir de l'eau",
                        "Vider l'estomac",
                        "Photos",
                        "Attendre"
                },
                0,
                R.drawable.noyade));

        questions.add(new Question(
                "Piqûre de guêpe 🐝. Danger si ?",
                new String[]{
                        "Ça gratte",
                        "Gonflement visage/gorge",
                        "Rougeur locale",
                        "Douleur"
                },
                1,
                R.drawable.piquredeguepe));

        questions.add(new Question(
                "Accident de la route 🚗. Ordre ?",
                new String[]{
                        "Alerter-Protéger-Secourir",
                        "Protéger-Alerter-Secourir",
                        "Secourir-Alerter-Protéger",
                        "Regarder"
                },
                1,
                R.drawable.accidentdelaroute));

        questions.add(new Question(
                "Insolation ☀️. Que faire ?",
                new String[]{
                        "Mettre au soleil",
                        "Mettre à l'ombre et hydrater",
                        "Donner du café",
                        "Couvrir"
                },
                1,
                R.drawable.insolation));

        questions.add(new Question(
                "Morsure de serpent 🐍 ?",
                new String[]{
                        "Aspirer le venin",
                        "Garrot très serré",
                        "Immobiliser et calmer",
                        "Courir"
                },
                2,
                R.drawable.morsuredeserpent));

        questions.add(new Question(
                "Entorse de cheville 🦶 ?",
                new String[]{
                        "Continuer de marcher",
                        "Masser fort",
                        "Repos et glace",
                        "Mettre du chaud"
                },
                2,
                R.drawable.entorsedecheville));

        questions.add(new Question(
                "Électrisation ⚡. Premier geste ?",
                new String[]{
                        "Toucher la victime",
                        "Couper le courant",
                        "Appeler après",
                        "Arroser d'eau"
                },
                1,
                R.drawable.electrisation));

        questions.add(new Question(
                "Hypoglycémie 🍬 ?",
                new String[]{
                        "Donner de l'eau",
                        "Donner du sucre",
                        "Faire dormir",
                        "Donner du sel"
                },
                1,
                R.drawable.hypoglycemie));
    }

    private void setupGame() {
        loadQuestions();
        Collections.shuffle(questions);
        currentQuestionIndex = 0;
        score = 0;
        updateScoreDisplay();
        showQuestion();
    }

    private void updateScoreDisplay() {
        scoreText.setText("(" + score + "/" + questions.size() + ")");
    }

    private void showQuestion() {
        if (currentQuestionIndex < questions.size()) {
            Question q = questions.get(currentQuestionIndex);
            btnNext.setVisibility(View.GONE);
            btnPrevious.setEnabled(currentQuestionIndex > 0);
            
            questionCard.setAlpha(0);
            questionCard.setTranslationY(50);
            questionCard.animate().alpha(1).translationY(0).setDuration(400).start();

            questionImage.setImageResource(q.imageResId);
            questionText.setText(q.question);
            btn1.setText(q.choices[0]);
            btn2.setText(q.choices[1]);
            btn3.setText(q.choices[2]);
            btn4.setText(q.choices[3]);
            
            resetButtonStyles();
            setButtonsEnabled(true);
        } else {
            saveScoreAndShowResult();
        }
    }

    private void saveScoreAndShowResult() {
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            Score newScore = new Score(userId, score, questions.size(), System.currentTimeMillis());
            db.collection("scores").add(newScore).addOnFailureListener(e -> 
                Toast.makeText(MainActivity.this, "Erreur sauvegarde score", Toast.LENGTH_SHORT).show());
        }
        showFinalScore();
    }

    private void checkAnswer(MaterialButton selectedBtn, int index) {
        setButtonsEnabled(false);
        animateButtonClick(selectedBtn);
        
        Question currentQ = questions.get(currentQuestionIndex);
        if (index == currentQ.correctAnswer) {
            score++;
            selectedBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            Toast.makeText(this, "Excellent ! ✅", Toast.LENGTH_SHORT).show();
        } else {
            selectedBtn.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F44336")));
            highlightCorrectAnswer(currentQ.correctAnswer);
            Toast.makeText(this, "Mauvaise réponse ❌", Toast.LENGTH_SHORT).show();
        }
        updateScoreDisplay();
        btnNext.setVisibility(View.VISIBLE);
    }

    private void animateButtonClick(View view) {
        view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100)
                .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                .start();
    }

    private void highlightCorrectAnswer(int correctIndex) {
        MaterialButton[] buttons = {btn1, btn2, btn3, btn4};
        buttons[correctIndex].setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
    }

    private void resetButtonStyles() {
        ColorStateList defaultColor = ColorStateList.valueOf(Color.parseColor("#6366F1")); // Indigo moderne
        btn1.setBackgroundTintList(defaultColor);
        btn2.setBackgroundTintList(defaultColor);
        btn3.setBackgroundTintList(defaultColor);
        btn4.setBackgroundTintList(defaultColor);
    }

    private void setButtonsEnabled(boolean enabled) {
        btn1.setEnabled(enabled);
        btn2.setEnabled(enabled);
        btn3.setEnabled(enabled);
        btn4.setEnabled(enabled);
    }

    private void showFinalScore() {
        btnNext.setVisibility(View.GONE);
        btnPrevious.setVisibility(View.GONE);
        questionImage.setVisibility(View.GONE);
        hospitalBtn.setVisibility(View.GONE);

        questionText.setText("Quiz terminé ! 🎉\nScore final : " + score + " / " + questions.size());

        btn1.setText("Recommencer 🔄");
        btn1.setVisibility(View.VISIBLE);
        btn1.setOnClickListener(v -> {
            btnPrevious.setVisibility(View.VISIBLE);
            hospitalBtn.setVisibility(View.VISIBLE);
            setupGame();
        });
        
        btn2.setText("Retour à l'accueil 🏠");
        btn2.setVisibility(View.VISIBLE);
        btn2.setEnabled(true);
        btn2.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
            finish();
        });

        btn3.setVisibility(View.GONE);
        btn4.setVisibility(View.GONE);
    }
}
