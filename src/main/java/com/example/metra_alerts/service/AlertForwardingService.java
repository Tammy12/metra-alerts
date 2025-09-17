package com.example.metra_alerts.service;

import com.example.metra_alerts.client.metra.MetraClient;
import com.example.metra_alerts.model.CanceledOrDelayedAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.repository.DepartureRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class AlertForwardingService {
    private MetraClient metraClient;
    private DepartureRepository departureRepository;
    private EmailService emailService;
    private final String url = "https://gtfsapi.metrarail.com";


    public void sendAlerts() {
        List<CanceledOrDelayedAlert> currentAlerts = metraClient.getAlerts();

        List<Departure> allDepartures = departureRepository.findAll();
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("America/Chicago"));

        resetAlerts(allDepartures, now);

        for (Departure departure : allDepartures) {
            if (isUpcomingDeparture(departure, now) && !departure.getAlerted()) {
                List<CanceledOrDelayedAlert> alertsToSend = getAllAlertsOnRoute(departure, currentAlerts);
                if (!alertsToSend.isEmpty()) {
                    // alert user here!
                    for (CanceledOrDelayedAlert alert : alertsToSend) {
                        emailService.send();
                        departure.setAlerted(true);
                    }
                }
            }
        }

        departureRepository.saveAll(allDepartures);
    }

    private void resetAlerts(List<Departure> allDepartures, ZonedDateTime now) {
        for(Departure departure : allDepartures) {
            if(!isUpcomingDeparture(departure, now) && departure.getAlerted()) {
                departure.setAlerted(false);
            }
        }
    }

    private List<CanceledOrDelayedAlert> getAllAlertsOnRoute(Departure departure, List<CanceledOrDelayedAlert> alerts) {
        List<CanceledOrDelayedAlert> alertsOnRoute = new ArrayList<>();
        for (CanceledOrDelayedAlert alert : alerts) {
            if (alert.getRoute() == null || departure.getRoute().equals(alert.getRoute())) {
                alertsOnRoute.add(alert);
            }
        }
        return alertsOnRoute;
    }

    private boolean isUpcomingDeparture(Departure departure, ZonedDateTime startTime) {
        LocalDate localDate = LocalDate.now(ZoneId.of(departure.getTimeZone()));
        LocalTime localTime = departure.getTime();
        ZoneId zoneId = ZoneId.of(departure.getTimeZone());
        ZonedDateTime departDateTime = ZonedDateTime.of(localDate, localTime, zoneId);

        long departureWindow = ChronoUnit.HOURS.between(startTime, departDateTime);
        return departureWindow >= 0 && departureWindow < 2;
    }
}
