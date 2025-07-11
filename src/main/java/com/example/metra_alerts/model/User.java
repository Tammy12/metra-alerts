package com.example.metra_alerts.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class User {
    @Id
    private Integer id;
    @Column(name = "phone_number")
    private String phoneNumber;
}
