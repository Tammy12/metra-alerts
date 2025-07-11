package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.sql.Time;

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
    private Time time;
    @Builder.Default
    private Boolean currentAlert = Boolean.FALSE;
}
