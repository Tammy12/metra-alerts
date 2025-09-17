package com.example.metra_alerts.client.metra.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class Alert {
    @JsonProperty("informed_entity")
    private List<InformedEntity> informedEntity;
    @JsonProperty("header_text")
    private TextContainer headerText;
    @JsonProperty("description_text")
    private TextContainer descriptionText;
}
