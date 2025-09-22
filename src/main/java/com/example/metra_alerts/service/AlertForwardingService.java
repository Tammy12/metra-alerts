package com.example.metra_alerts.service;

import com.example.metra_alerts.client.metra.MetraService;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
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
    private MetraService metraService;
    private DepartureRepository departureRepository;
    private EmailService emailService;
    private CurrentTimeService currentTimeService;


    public void sendAlerts() {
        List<ServiceDisruptionAlert> currentAlerts = metraService.getAlerts();
        List<Departure> allDepartures = departureRepository.findAll();
        ZonedDateTime now = currentTimeService.nowZonedDateTime("America/Chicago");

        resetAlerts(allDepartures, now);

        for (Departure departure : allDepartures) {
            if (isUpcomingDeparture(departure, now) && !departure.getAlerted()) {
                List<ServiceDisruptionAlert> alertsToSend = getAllAlertsOnRoute(departure, currentAlerts);
                if (!alertsToSend.isEmpty()) {
                    // alert user here!
                    for (ServiceDisruptionAlert alert : alertsToSend) {
                        emailService.send();
                        departure.setAlerted(true);
                        departureRepository.save(departure);
                    }
                }
            }
        }
    }

    private void resetAlerts(List<Departure> allDepartures, ZonedDateTime now) {
        for(Departure departure : allDepartures) {
            if(!isUpcomingDeparture(departure, now) && departure.getAlerted()) {
                departure.setAlerted(false);
                departureRepository.save(departure);
            }
        }
    }

    private List<ServiceDisruptionAlert> getAllAlertsOnRoute(Departure departure, List<ServiceDisruptionAlert> alerts) {
        List<ServiceDisruptionAlert> alertsOnRoute = new ArrayList<>();
        for (ServiceDisruptionAlert alert : alerts) {
            if (alert.getRoute() == null || departure.getRoute().equals(alert.getRoute())) {
                alertsOnRoute.add(alert);
            }
        }
        return alertsOnRoute;
    }

    private boolean isUpcomingDeparture(Departure departure, ZonedDateTime startTime) {
        LocalDate localDate = currentTimeService.nowLocalDate(departure.getTimeZone());
        LocalTime localTime = departure.getTime();
        ZoneId zoneId = ZoneId.of(departure.getTimeZone());
        ZonedDateTime departDateTime = ZonedDateTime.of(localDate, localTime, zoneId);

        long departureWindow = ChronoUnit.MINUTES.between(startTime, departDateTime);
        return departureWindow >= 0 && departureWindow < 120;
    }
}
