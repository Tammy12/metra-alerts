package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@EqualsAndHashCode
@AllArgsConstructor
@NoArgsConstructor
@Builder(toBuilder = true)
public class UserDto {
    private Integer id;
    @NotBlank
    private String phoneNumber; // how to validate?
//    private List<Departure> departures = new ArrayList<>();
}
