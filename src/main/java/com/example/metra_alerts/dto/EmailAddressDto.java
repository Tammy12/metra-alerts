package com.example.metra_alerts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
@Builder(toBuilder = true)
public class EmailAddressDto {
    @NotBlank
    @Pattern(regexp = "[+][1][0-9]{10}")
    private String emailAddress;
}
