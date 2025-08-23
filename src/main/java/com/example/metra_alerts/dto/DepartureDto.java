package com.example.metra_alerts.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalTime;
import java.time.ZoneId;

@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
// COMMENT: put your DTOs in a different folder called dto
public class DepartureDto {
    private Integer id;
    @NotNull
    private Route route;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm")
    @NotNull
    private LocalTime time;
    @NotNull
    private ZoneId timeZone;
    @Builder.Default
    // COMMENT: let's omit this from the DTO. It's really an internal mechanism that doesn't provide insight to the user.
    private Boolean currentAlert = Boolean.FALSE;
}
