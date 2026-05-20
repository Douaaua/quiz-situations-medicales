package com.example.quizsituationsmdicales_moghazi;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatbotActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 100;
    private static final int RECORD_AUDIO_PERMISSION_CODE = 101;

    private RecyclerView rvChat;
    private EditText etMessage;
    private MaterialButton btnSend, btnBackChat, btnMic;
    private ChatAdapter adapter;
    private List<Message> messageList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatbot);

        // Liaison UI
        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBackChat = findViewById(R.id.btnBackChat);
        btnMic = findViewById(R.id.btnMic);

        // Configuration RecyclerView
        messageList = new ArrayList<>();
        adapter = new ChatAdapter(messageList);
        rvChat.setAdapter(adapter);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChat.setLayoutManager(layoutManager);

        // Retour
        btnBackChat.setOnClickListener(v -> finish());

        // Message de bienvenue
        addBotMessage("Bonjour ! Je suis votre assistant médical IA. Comment puis-je vous aider ? 🚑\nCliquez sur le micro 🎤 pour me parler ou écrivez votre question.");

        // Bouton Envoyer
        btnSend.setOnClickListener(v -> {
            String userMsg = etMessage.getText().toString().trim();
            if (!userMsg.isEmpty()) {
                sendMessage(userMsg);
            }
        });

        // Bouton Micro (Speech to Text)
        btnMic.setOnClickListener(v -> {
            checkPermissionAndStartSpeech();
        });
    }

    private void sendMessage(String message) {
        addUserMessage(message);
        etMessage.setText("");
        processResponse(message.toLowerCase());
    }

    private void checkPermissionAndStartSpeech() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION_CODE);
        } else {
            startSpeechToText();
        }
    }

    private void startSpeechToText() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        
        // Forcer le français de France pour une meilleure précision
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR");
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fr-FR");
        intent.putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "fr-FR");
        
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Je vous écoute (en français)...");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
            // Animation simple
            btnMic.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200).withEndAction(() -> btnMic.animate().scaleX(1f).scaleY(1f).start());
        } catch (Exception e) {
            Toast.makeText(this, "La reconnaissance vocale n'est pas disponible sur votre appareil.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String spokenText = result.get(0);
                etMessage.setText(spokenText);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RECORD_AUDIO_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechToText();
            } else {
                Toast.makeText(this, "Permission micro refusée. Vous ne pouvez pas utiliser la voix.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addUserMessage(String message) {
        messageList.add(new Message(message, Message.SENT_BY_USER));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
    }

    private void addBotMessage(String message) {
        messageList.add(new Message(message, Message.SENT_BY_BOT));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
    }

    private void processResponse(String msg) {
        new Handler().postDelayed(() -> {
            if (msg.contains("brûlure") || msg.contains("brule")) {
                addBotMessage("Pour une brûlure thermique 🔥 :\n1. Arrosez immédiatement avec de l'eau tiède pendant 15 min.\n2. Ne mettez ni beurre ni huile.\n3. Si grave, appelez le 15.");
            } else if (msg.contains("avc") || msg.contains("paralysie")) {
                addBotMessage("Signes d'un AVC 🧠 :\n- Bouche déformée.\n- Faiblesse d'un côté.\n- Parole difficile.\nACTION : Appelez le 15 immédiatement !");
            } else if (msg.contains("étouffe") || msg.contains("etouffe")) {
                addBotMessage("Étouffement 🍏 :\nSi respiration impossible : donnez 5 claques dans le dos, puis 5 compressions abdominales.");
            } else if (msg.contains("saigne") || msg.contains("sang")) {
                addBotMessage("Saignement 🩸 : Allongez la victime et appuyez fort sur la plaie avec un linge propre.");
            } else if (msg.contains("malaise") || msg.contains("évanouit")) {
                addBotMessage("Malaise 😴 : Allongez la personne, vérifiez la respiration et mettez en PLS si nécessaire.");
            } else if (msg.contains("urgence") || msg.contains("aide")) {
                addBotMessage("En cas d'urgence vitale 🆘, composez le 15 ou le 112.");
            } else {
                addBotMessage("Je ne suis pas sûr de comprendre. Je peux vous aider pour : Brûlures, AVC, Étouffement, Saignements.");
            }
        }, 1000);
    }
}
