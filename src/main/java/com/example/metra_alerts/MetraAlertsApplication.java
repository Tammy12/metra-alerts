package com.example.metra_alerts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MetraAlertsApplication {

	public static void main(String[] args) {
		SpringApplication.run(MetraAlertsApplication.class, args);
	}

}
