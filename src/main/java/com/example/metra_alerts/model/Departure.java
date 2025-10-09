package com.example.metra_alerts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.*;

@Entity
// COMMENT: lower case table name
@Table(name = "DEPARTURE")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class Departure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name =" id")
    private Integer id;
    @Column(name = "user_id")
    private Integer userId;
    @Column(name = "route")
    @Enumerated(EnumType.STRING)
    private Route route;
    @Column(name = "time")
    private LocalTime time;
    @Column(name = "time_zone")
    private String timeZone;
    @Column(name = "alerted")
    private Boolean alerted;
}
