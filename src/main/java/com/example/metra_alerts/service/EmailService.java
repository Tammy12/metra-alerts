package com.example.metra_alerts.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender emailSender;

    public void send() {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setSubject("This is my second test");
        message.setText("This is the text again.");
        emailSender.send(message); // don't i need to await or something?
    }
}
