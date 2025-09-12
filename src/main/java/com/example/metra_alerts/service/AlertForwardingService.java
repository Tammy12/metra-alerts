package com.example.metra_alerts.service;

import com.example.metra_alerts.model.CanceledOrDelayedAlert;
import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.MetraAlert;
import com.example.metra_alerts.repository.DepartureRepository;
import lombok.AllArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class AlertForwardingService {
    private RestTemplate restTemplate;
    private DepartureRepository departureRepository;
    private EmailService emailService;
    private final String url = "https://gtfsapi.metrarail.com";

    public void sendAlerts() {
        ResponseEntity<List<MetraAlert>> response = this.restTemplate.exchange(this.url + "/gtfs/alerts", HttpMethod.GET, null, new ParameterizedTypeReference<List<MetraAlert>>() {
        });
        List<MetraAlert> filteredAlerts = filterAlerts(response.getBody()); // could be no body or exception!!

        List<CanceledOrDelayedAlert> currentAlerts = new ArrayList<>();
        for (MetraAlert mAlert : filteredAlerts) {
            Optional<CanceledOrDelayedAlert> cdAlert = createCanceledOrDelayedAlert(mAlert);
            if (cdAlert.isPresent()) {
                currentAlerts.add(cdAlert.get());
            }
        }

        List<Departure> upcomingDepartures = new ArrayList<>();

        List<Departure> allDepartures = departureRepository.findAll();
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("America/Chicago"));

        for (Departure departure : allDepartures) {
            if (isUpcomingDeparture(departure, now)) {
                upcomingDepartures.add(departure);
            } else {
                departure.setAlerted(false);
            }
        }

        for (Departure departure : upcomingDepartures) {
            if (!departure.getAlerted()) {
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
    }

    private List<CanceledOrDelayedAlert> getAllAlertsOnRoute(Departure departure, List<CanceledOrDelayedAlert> alerts) {
        List<CanceledOrDelayedAlert> alertsOnRoute = new ArrayList<>();
        for (CanceledOrDelayedAlert alert : alerts) {
            if (alert.getRouteId() == null || departure.getRoute().routeId.equals(alert.getRouteId())) {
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

    private List<MetraAlert> filterAlerts(List<MetraAlert> allAlerts) {
        return allAlerts.stream()
                .filter(mAlert -> mAlert.getAlert().getHeaderText().getTranslation().stream()
                        .anyMatch(header -> header.getText().toLowerCase().contains("delay")
                                || header.getText().toLowerCase().contains("cancel")))
                .collect(Collectors.toList());
    }

    private Optional<CanceledOrDelayedAlert> createCanceledOrDelayedAlert(MetraAlert alert) {
        Optional<String> routeId = alert.getAlert().getInformedEntity().stream()
                .findFirst()
                .map(entity -> entity.getRouteId());
        Boolean isDelayed = alert.getAlert().getHeaderText().getTranslation().stream()
                .anyMatch(header -> header.getText().toLowerCase().contains("delay"));
        Optional<String> headerText = alert.getAlert().getHeaderText().getTranslation().stream()
                .filter(header -> header.getLanguage().equals("en"))
                .findFirst()
                .map(header -> header.getText());
        Optional<String> descText = alert.getAlert().getDescriptionText().getTranslation().stream()
                .filter(desc -> desc.getLanguage().equals("en"))
                .findFirst()
                .map(desc -> desc.getText());

        if (headerText.isPresent()) {
            CanceledOrDelayedAlert cdAlert = CanceledOrDelayedAlert.builder()
                    .routeId(routeId.orElse(null))
                    .delayed(isDelayed)
                    .header(headerText.get())
                    .description(descText.orElse(null))
                    .build();
            return Optional.of(cdAlert);
        } else {
            return Optional.empty();
        }
    }
}
