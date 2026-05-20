package com.example.quizsituationsmdicales_moghazi;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class EmergencyActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        MaterialButton btnFindHospitalReal = findViewById(R.id.btnFindHospitalReal);
        MaterialButton btnBackToQuiz = findViewById(R.id.btnBackToQuiz);

        btnFindHospitalReal.setOnClickListener(v -> {
            // geo:0,0?q=hospital force la recherche autour de la position actuelle détectée par Maps
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=hospital");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                Toast.makeText(this, "Google Maps n'est pas installé. Ouverture du navigateur...", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/hospital")));
            }
        });

        btnBackToQuiz.setOnClickListener(v -> finish());
    }
}
