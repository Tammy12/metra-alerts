package com.example.metra_alerts.service;

import com.example.metra_alerts.model.Route;
//import com.icegreen.greenmail.spring.GreenMailBean;
import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

//@SpringBootTest(classes = {EmailService.class, MailSenderAutoConfiguration.class}) // comment: why doesn't need this?
@SpringBootTest
public class EmailServiceTests {
    @Autowired
    private EmailService emailService;

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(GreenMailConfiguration
                    .aConfig()
                    .withUser("foo@localhost", "foo", "foo-pwd"));

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.mail.host", () -> "127.0.0.1");
        registry.add("spring.mail.port", () -> 3025);
        registry.add("spring.mail.username", () -> "foo");
        registry.add("spring.mail.password", () -> "foo-pwd");
    }

    @Test
    public void test() throws MessagingException, IOException {
        // act
        emailService.send("foo@localhost", Route.UPN, "Here is our test.", "yay!");

        // assert
        Optional<MimeMessage> messageOptional = Arrays.stream(greenMail.getReceivedMessages()).findFirst();
        assertThat(messageOptional).isPresent();
        MimeMessage receivedMessage = messageOptional.get();
        assertThat(Arrays.stream(receivedMessage.getRecipients(Message.RecipientType.TO)).count()).isEqualTo(1);
        assertThat(receivedMessage.getRecipients(Message.RecipientType.TO)[0].toString()).isEqualTo("foo@localhost");
        assertThat(receivedMessage.getSubject()).isEqualTo("Metra Alerts: Service Disruption for " + Route.UPN.getRouteId());
        assertThat(receivedMessage.getContent().toString()).contains("Here is our test.");
        assertThat(receivedMessage.getContent().toString()).contains("yay!");
    }
}
