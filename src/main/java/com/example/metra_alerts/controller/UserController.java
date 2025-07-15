package com.example.metra_alerts.controller;

import com.example.metra_alerts.model.DepartureDto;
import com.example.metra_alerts.model.PhoneNumberDto;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.UserDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Time;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@RestController
public class UserController {

    @PostMapping("/users")
    public ResponseEntity<UserDto> createNewUser(@RequestBody UserDto user) {
        user.setId(null);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        UserDto dto = UserDto.builder()
                .id(12)
                .phoneNumber("3121231234")
                .build();
        return new ResponseEntity<List<UserDto>>(List.of(dto), HttpStatus.OK);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Integer id) {
        UserDto userDto = UserDto.builder()
                .id(id)
                .phoneNumber("3121231234")
                .build();
        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // phone number endpoint

    @PatchMapping("/users/{id}/phone-number")
    public ResponseEntity<UserDto> updatePhoneNumber(@PathVariable Integer id, @RequestBody PhoneNumberDto phoneNumber) {
        UserDto userDto = UserDto.builder()
                .id(id)
                .phoneNumber(phoneNumber.getPhoneNumber())
                .build();
        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }

    // departures endpoints

    @PostMapping("/users/{id}/departures")
    public ResponseEntity<DepartureDto> createNewDeparture(@PathVariable Integer id, @RequestBody DepartureDto departureDto) {
        departureDto.setId(null);


        return new ResponseEntity<>(departureDto, HttpStatus.OK);
    }

    @GetMapping("/users/{id}/departures")
    public ResponseEntity<List<DepartureDto>> getAllDepartures(@PathVariable Integer id) {
        DepartureDto dto = DepartureDto.builder()
                .id(122)
                .route(Route.UPN)
                .time(LocalTime.NOON)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        return new ResponseEntity<>(List.of(dto), HttpStatus.OK);
    }

    @GetMapping("/users/{id}/departures/{departureId}")
    public ResponseEntity<DepartureDto> getDepartureById(@PathVariable Integer id, @PathVariable Integer departureId) {
        DepartureDto dto = DepartureDto.builder()
                .id(departureId)
                .route(Route.UPN)
                .time(LocalTime.MIDNIGHT)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @DeleteMapping("/users/{id}/departures/{departureId}")
    public ResponseEntity<Void> deleteDeparture(@PathVariable Integer id, @PathVariable Integer departureId) {
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
