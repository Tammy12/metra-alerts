package com.example.metra_alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
// COMMENT: define a separate configuration class for this annotation. That'll make it easier for testing I think
@EnableScheduling
public class MetraAlertsApplication {

	public static void main(String[] args) {
		SpringApplication.run(MetraAlertsApplication.class, args);
	}

}
