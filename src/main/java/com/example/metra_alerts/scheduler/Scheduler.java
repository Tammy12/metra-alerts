package com.example.metra_alerts.scheduler;


import com.example.metra_alerts.model.CanceledOrDelayedAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.service.AlertForwardingService;
import com.example.metra_alerts.service.MetraApiClientService;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

// I would move this to a package called scheduler or scheduled
@Component
@AllArgsConstructor
public class Scheduler {
    private MetraApiClientService metraApiClientService;
    private AlertForwardingService alertForwardingService;
    private static Logger log = LoggerFactory.getLogger(Scheduler.class);

    // COMMENT: make this configurable in your application.yml file.
    // That will make testing easier too because you'll be able to set it to a shorter interval for tests
    // Hint: you'll want to use fixedRateString with Spring-style "${...}" placeholders I think (look at the javadoc)
    @Scheduled(fixedRate = 600000) // every 10 minutes (600 seconds)
    public void callMetraApi() {
        log.info("Hello {}", LocalTime.now());
        // COMMENT: you should define a separate client for metra and you should define a separate service for your
        // scheduled business logic that you run
        List<CanceledOrDelayedAlert> alerts = metraApiClientService.getAlerts();
        List<Departure> departures = alertForwardingService.getUpcomingDepartures();

        for (Departure departure : departures) {
            if (!departure.getAlerted()) {
                List<CanceledOrDelayedAlert> alertsToSend = alertForwardingService.getAllAlertsOnRoute(departure, alerts);
                if (!alertsToSend.isEmpty()) {
                    // alert user here!
                    departure.setAlerted(true);
                }
            }
        }
    }
}
