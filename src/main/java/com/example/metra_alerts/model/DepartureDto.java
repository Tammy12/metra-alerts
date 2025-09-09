package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalTime;
import java.time.ZoneId;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class DepartureDto {
    private Integer id;
    @NotNull
    private Route route;
    @NotNull
    private LocalTime time;
    @NotNull
    private ZoneId timeZone;
    @Builder.Default
    private Boolean currentAlert = Boolean.FALSE;
}
