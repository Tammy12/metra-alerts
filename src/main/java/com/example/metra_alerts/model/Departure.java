package com.example.metra_alerts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.time.*;

@Entity
@Table(name = "DEPARTURE_DETAILS")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class Departure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private Route route;
    private LocalTime time;
    @Column(name = "time_zone")
    private String timeZone;
    @Column(name = "current_alert")
    private Boolean currentAlert;
}
