package com.example.metra_alerts.client.metra.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder(toBuilder = true)
public class TextContainer {
    private List<Translation> translation;
}
