package com.example.btl;

public class ChatMessage {
    private String message;
    private boolean isAI;
    private String date;

    public ChatMessage(String message, boolean isAI, String date) {
        this.message = message;
        this.isAI = isAI;
        this.date = date;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isAI() { return isAI; }
    public void setAI(boolean AI) { isAI = AI; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}