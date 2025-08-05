package com.example.metra_alerts.controller;

import com.example.metra_alerts.exception.UserNotFoundException;
import com.example.metra_alerts.model.DepartureDto;
import com.example.metra_alerts.model.PhoneNumberDto;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.UserDto;
import com.example.metra_alerts.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

@RestController
@AllArgsConstructor
public class UserController {
    private UserService userService;

    @PostMapping("/users")
    public ResponseEntity<UserDto> createNewUser(@RequestBody UserDto user) {
        user.setId(null);
        UserDto createdUser = userService.createNewUser(user);
        return new ResponseEntity<>(createdUser, HttpStatus.OK);
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<UserDto> allUsers = userService.getAllUsers();
        return new ResponseEntity<>(allUsers, HttpStatus.OK);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserDto> getUserById(@PathVariable Integer id) {
        Optional<UserDto> user = userService.getUserById(id);
        if (user.isPresent()) {
            return new ResponseEntity<>(user.get(), HttpStatus.OK);
        }
        else throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found.");
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    // phone number endpoint

    @PatchMapping("/users/{id}/phone-number")
    public ResponseEntity<UserDto> updatePhoneNumber(@PathVariable Integer id, @RequestBody @Validated PhoneNumberDto phoneNumber) {
        try {
            UserDto user = userService.updatePhoneNumber(id, phoneNumber);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    // departures endpoints

    @PostMapping("/users/{id}/departures")
    public ResponseEntity<DepartureDto> createNewDeparture(@PathVariable Integer id, @RequestBody @Validated DepartureDto departureDto) {
        departureDto.setId(null);
        try {
            DepartureDto created = userService.createNewDeparture(id, departureDto);
            return new ResponseEntity<>(created, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @GetMapping("/users/{id}/departures")
    public ResponseEntity<List<DepartureDto>> getAllDepartures(@PathVariable Integer id) {
        List<DepartureDto> departures = userService.getAllDeparturesWithUserId(id);
        return new ResponseEntity<>(departures, HttpStatus.OK);
    }

    @GetMapping("/users/{id}/departures/{departureId}")
    public ResponseEntity<DepartureDto> getDepartureById(@PathVariable Integer id, @PathVariable Integer departureId) {
        return userService.getDepartureByIdAndUserId(departureId, id)
                .map(departureDto -> new ResponseEntity<>(departureDto, HttpStatus.OK))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Departure not found."));
    }

    @DeleteMapping("/users/{id}/departures/{departureId}")
    public ResponseEntity<Void> deleteDeparture(@PathVariable Integer id, @PathVariable Integer departureId) {
        userService.deleteDeparture(departureId, id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
