package com.example.metra_alerts.model;

import lombok.Data;

import java.util.List;

@Data
public class Alert {
    private List<InformedEntity> informed_entity;
    private TextContainer header_text;
    private TextContainer description_text;
}
