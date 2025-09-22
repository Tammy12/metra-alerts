package com.example.metra_alerts.client.metra.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class MetraAlert {
    private Alert alert;
}
