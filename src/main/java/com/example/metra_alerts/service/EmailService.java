package com.example.metra_alerts.service;

import com.example.metra_alerts.model.Route;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {
    private JavaMailSender emailSender;
    private String fromEmail;

    public EmailService(
            JavaMailSender javaMailSender,
            @Value("${email.from}")String fromEmail) {
        this.emailSender = javaMailSender;
        this.fromEmail = fromEmail;
    }

    public boolean send(String recipient, Route route, String alertHeader, String alertDesc) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(recipient);
        message.setFrom(fromEmail);
        message.setSubject("Metra Alerts: Service Disruption for " + route.getRouteId());
        message.setText(alertHeader + "\n\n" + alertDesc);
        log.info("fromEmail is: " + fromEmail);
        try {
            emailSender.send(message); // don't i need to await or something?
            return true;
        } catch (MailException e) {
            log.error("Error on sending email: ", e);
            return false;
        }

    }
}
