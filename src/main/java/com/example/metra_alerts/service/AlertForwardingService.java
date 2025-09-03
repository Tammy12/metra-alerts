package com.example.metra_alerts.service;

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
import java.util.Optional;

@Service
@AllArgsConstructor
public class AlertForwardingService {
    private DepartureRepository departureRepository;

    public List<Departure> getUpcomingDepartures() {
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

        return upcomingDepartures;
    }

    public boolean isUpcomingDeparture(Departure departure, ZonedDateTime startTime) {
        LocalDate localDate = LocalDate.now(ZoneId.of(departure.getTimeZone()));
        LocalTime localTime = departure.getTime();
        ZoneId zoneId = ZoneId.of(departure.getTimeZone());
        ZonedDateTime departDateTime = ZonedDateTime.of(localDate, localTime, zoneId);

        long departureWindow = ChronoUnit.HOURS.between(startTime, departDateTime);
        return departureWindow >= 0 && departureWindow < 2;
    }

    public List<CanceledOrDelayedAlert> getAllAlertsOnRoute(Departure departure, List<CanceledOrDelayedAlert> alerts) {
        List<CanceledOrDelayedAlert> alertsOnRoute = new ArrayList<>();
        for (CanceledOrDelayedAlert alert : alerts) {
            if (alert.getRouteId() == null || departure.getRoute().routeId.equals(alert.getRouteId())) {
                alertsOnRoute.add(alert);
            }
        }
        return alertsOnRoute;
    }
}
