package com.example.metra_alerts.client.metra.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder(toBuilder = true)
public class Translation {
    private String text;
    private String language;
}
