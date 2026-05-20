package com.example.quizsituationsmdicales_moghazi;

public class Score {
    private String userId;
    private int score;
    private int totalQuestions;
    private long timestamp;

    public Score() {
        // Required for Firestore
    }

    public Score(String userId, int score, int totalQuestions, long timestamp) {
        this.userId = userId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.timestamp = timestamp;
    }

    public String getUserId() { return userId; }
    public int getScore() { return score; }
    public int getTotalQuestions() { return totalQuestions; }
    public long getTimestamp() { return timestamp; }
}
