package com.example.metra_alerts.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CanceledOrDelayedAlert {
    private String routeId;
    private Boolean delayed;
    private String header;
    private String description;
}
