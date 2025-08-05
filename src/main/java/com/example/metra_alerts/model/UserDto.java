package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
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
    @Pattern(regexp = "[+][1][0-9]{10}")
    private String phoneNumber;
//    private List<Departure> departures = new ArrayList<>();
}
