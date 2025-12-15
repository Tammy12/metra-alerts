package com.example.metra_alerts.controller;

import com.example.metra_alerts.client.openai.OpenAIService;
import com.example.metra_alerts.dto.EmailDto;
import com.example.metra_alerts.exception.UserNotFoundException;
import com.example.metra_alerts.dto.DepartureDto;
import com.example.metra_alerts.dto.PhoneNumberDto;
import com.example.metra_alerts.dto.UserDto;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.service.EmailService;
import com.example.metra_alerts.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@AllArgsConstructor
public class UserController {
    private UserService userService;
    private EmailService emailService;
    private OpenAIService openAIService;

    @GetMapping("/openai")
    public ResponseEntity<String> testAI() {
        String result = openAIService.alertCurrentlyInactive("Metra Alert MD-N - Forest Glen Station Rehabilitation",
                "Beginning Wednesday, October 22, the north half of Platform 1 (inbound platform) will be closed for rehabilitation until the end of November.\n\nPassengers must use the south half of Platform 1 to board the trains.").toString();
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/users")
    public ResponseEntity<UserDto> createNewUser(@RequestBody @Validated UserDto user) {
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
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    @PostMapping("/users/{id}/send-email")
    public ResponseEntity<Void> sendEmail(@PathVariable Integer id) {
        userService.getUserById(id)
                .ifPresent(user -> emailService.send(user.getEmail(), Route.UPN, "some alert header", "some alert description"));
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PatchMapping("/users/{id}/phone-number")
    public ResponseEntity<UserDto> updatePhoneNumber(@PathVariable Integer id, @RequestBody @Validated PhoneNumberDto phoneNumber) {
        try {
            UserDto user = userService.updatePhoneNumber(id, phoneNumber);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    @PatchMapping("/users/{id}/email")
    public ResponseEntity<UserDto> updateEmail(@PathVariable Integer id, @RequestBody @Validated EmailDto email) {
        try {
            UserDto user = userService.updateEmail(id, email);
            return new ResponseEntity<>(user, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

    // COMMENT: Nit: call the id "userId" instead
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
        try {
            List<DepartureDto> departures = userService.getAllDeparturesWithUserId(id);
            return new ResponseEntity<>(departures, HttpStatus.OK);
        } catch (UserNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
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
