package com.example.metra_alerts.service;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
public class CurrentTimeService {
    public ZonedDateTime nowZonedDateTime(String zoneId) {
        return ZonedDateTime.now(ZoneId.of(zoneId));
    }

    public LocalDate nowLocalDate(String zoneId) {
        return LocalDate.now(ZoneId.of(zoneId));
    }
}
