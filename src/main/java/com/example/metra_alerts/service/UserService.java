package com.example.metra_alerts.service;

import com.example.metra_alerts.dto.DepartureDto;
import com.example.metra_alerts.dto.PhoneNumberDto;
import com.example.metra_alerts.dto.UserDto;
import com.example.metra_alerts.exception.UserNotFoundException;
import com.example.metra_alerts.model.*;
import com.example.metra_alerts.repository.DepartureRepository;
import com.example.metra_alerts.repository.UserRepository;
import com.example.metra_alerts.translator.DepartureTranslator;
import com.example.metra_alerts.translator.UserTranslator;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class UserService {
    private UserRepository userRepository;
    private UserTranslator userTranslator;
    private DepartureRepository departureRepository;
    private DepartureTranslator departureTranslator;

    public UserDto createNewUser(UserDto userDto) {
        User entityToCreate = userTranslator.dtoToEntity(userDto);
        User createdEntity = userRepository.save(entityToCreate);
        return userTranslator.entityToDto(createdEntity);
    }

    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDto> dtos = new ArrayList<>();
        for (User user : users) {
            dtos.add(userTranslator.entityToDto(user));
        }
        return dtos;
    }

    public Optional<UserDto> getUserById(Integer id) {
        return userRepository.findById(id)
                .map(user -> userTranslator.entityToDto(user));
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    // Phone number service

    public UserDto updatePhoneNumber(Integer userId, PhoneNumberDto phoneNumber) throws UserNotFoundException {
        // COMMENT: you can do this instead if you want
//        return userRepository.findById(userId)
//                .map(user -> user.toBuilder().phoneNumber(phoneNumber.getPhoneNumber()).build())
//                .map(userRepository::save)
//                .map(userTranslator::entityToDto)
//                .orElseThrow(UserNotFoundException::new);
        Optional<User> found = userRepository.findById(userId);
        if (found.isEmpty()) {
            throw new UserNotFoundException();
        } else {
            User user = found.get();
            user.setPhoneNumber(phoneNumber.getPhoneNumber());
            User updatedUser = userRepository.save(user);
            return userTranslator.entityToDto(updatedUser);
        }
    }

    // Departure service

    public DepartureDto createNewDeparture(Integer userId, DepartureDto departureDto) {
        Optional<User> found = userRepository.findById(userId);

        if (found.isEmpty()) {
            // COMMENT: because it's a subclass of RuntimeException
            throw new UserNotFoundException(); // why does this not have to be in signature?
        } else {
            Departure departure = departureTranslator.dtoToEntity(departureDto)
                    .toBuilder()
                    .userId(userId)
                    .alerted(false)
                    .build();
            departure.setTime(departure.getTime().truncatedTo(ChronoUnit.MINUTES));
            Departure newDeparture = departureRepository.save(departure);
            return departureTranslator.entityToDto(newDeparture);
        }
    }

    public List<DepartureDto> getAllDeparturesWithUserId(Integer userId) throws UserNotFoundException {
        // COMMENT: should we check for the user to exist here?
        if (userRepository.findById(userId).isEmpty()) {
            throw new UserNotFoundException();
        }

        List<Departure> departures = departureRepository.findAllByUserId(userId);
        List<DepartureDto> results = new ArrayList<>();
        for (Departure dep : departures) {
            results.add(departureTranslator.entityToDto(dep));
        }
        return results;
    }

    public Optional<DepartureDto> getDepartureByIdAndUserId(Integer departureId, Integer userId) {
        return departureRepository.findByIdAndUserId(departureId, userId)
                .map(departure -> departureTranslator.entityToDto(departure));
    }

    public void deleteDeparture(Integer departureId, Integer userId) {
        departureRepository.findByIdAndUserId(departureId, userId)
                .ifPresent(departure -> departureRepository.delete(departure));
    }
}
