package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
@Builder(toBuilder = true)
public class PhoneNumberDto {
    @NotBlank
    private String phoneNumber;
}
