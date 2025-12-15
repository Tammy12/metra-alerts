package com.example.metra_alerts.service;

import com.example.metra_alerts.client.metra.MetraService;
import com.example.metra_alerts.client.openai.OpenAIService;
import com.example.metra_alerts.model.ServiceDisruptionAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.User;
import com.example.metra_alerts.repository.DepartureRepository;
import com.example.metra_alerts.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
@Slf4j
public class AlertForwardingService {
    private MetraService metraService;
    private DepartureRepository departureRepository;
    private UserRepository userRepository;
    private EmailService emailService;
    private CurrentTimeService currentTimeService;
    private OpenAIService openAIService;


    public void sendAlerts() {
        List<ServiceDisruptionAlert> currentAlerts = metraService.getFilteredAlerts();
        List<Departure> allDepartures = departureRepository.findAll();
        ZonedDateTime now = currentTimeService.nowZonedDateTime("America/Chicago");

        resetAlerts(allDepartures, now);


        for (Departure departure : allDepartures) {
            if (isUpcomingDeparture(departure, now) && !departure.getAlerted()) {
                List<ServiceDisruptionAlert> alertsToSend = getAllAlertsOnRoute(departure, currentAlerts);
                if (!alertsToSend.isEmpty()) {
                    for (ServiceDisruptionAlert alert : alertsToSend) {
                        Optional<User> user = userRepository.findById(departure.getUserId());
                        if (user.isEmpty()) {
                            log.info("Could not send alert: User " + departure.getUserId() + " not found for Departure " + departure.getId());
                        } else {
                            boolean alertIsCurrentlyInactive = openAIService.alertCurrentlyInactive(alert.getHeader(), alert.getDescription());
                            if (!alertIsCurrentlyInactive) {
                                boolean emailSent = emailService.send(user.get().getEmail(), departure.getRoute(), alert.getHeader(), alert.getDescription());
                                if (emailSent) {
                                    departure.setAlerted(true);
                                    departureRepository.save(departure);
                                }
                            }
                        }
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
