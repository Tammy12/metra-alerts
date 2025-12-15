package com.example.metra_alerts.exception;

public class BadAIResponseException extends Exception {
    public BadAIResponseException(String message) {
        super("OpenAI returned an unexpected response. " + message);
    }
}
