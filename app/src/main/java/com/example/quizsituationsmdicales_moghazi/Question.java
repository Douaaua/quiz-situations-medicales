package com.example.quizsituationsmdicales_moghazi;

public class Question {
    String question;
    String[] choices;
    int correctAnswer;
    int imageResId;

    public Question(String question, String[] choices, int correctAnswer, int imageResId) {
        this.question = question;
        this.choices = choices;
        this.correctAnswer = correctAnswer;
        this.imageResId = imageResId;
    }
}
