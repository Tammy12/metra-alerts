package com.example.metra_alerts.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class PhoneNumberDto {
    @NotBlank
    private String phoneNumber;
}
