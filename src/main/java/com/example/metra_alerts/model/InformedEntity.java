package com.example.metra_alerts.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class InformedEntity {
    @JsonProperty("route_id")
    private String routeId;
}
