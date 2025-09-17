package com.example.metra_alerts.exception;

public class UserNotFoundException extends RuntimeException {
  public UserNotFoundException() {
    super("User not found.");
  }
}
