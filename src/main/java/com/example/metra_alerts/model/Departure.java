package com.example.metra_alerts.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.sql.Time;

@Entity
public class Departure {
    @Id
    private Integer id;
    private Route route;
    private Time time;
    private Boolean currentAlert;
}
