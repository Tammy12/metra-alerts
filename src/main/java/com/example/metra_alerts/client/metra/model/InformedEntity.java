package com.example.metra_alerts.client.metra.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class InformedEntity {
    @JsonProperty("route_id")
    private String routeId;
}
