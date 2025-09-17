package com.example.metra_alerts.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CanceledOrDelayedAlert {
    private Route route;
    private Type type;
    private String header;
    private String description;
}
