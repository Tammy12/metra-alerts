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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class UserServiceTests {
    private UserRepository userRepository;
    private UserTranslator userTranslator;
    private UserService userService;
    private DepartureRepository departureRepository;
    private DepartureTranslator departureTranslator;


    @BeforeEach
    public void BeforeEach() {
        userRepository = mock(UserRepository.class);
        userTranslator = new UserTranslator();
        departureRepository = mock(DepartureRepository.class);
        departureTranslator = new DepartureTranslator();
        userService = new UserService(userRepository, userTranslator, departureRepository, departureTranslator);
    }

    @Test
    public void testCreateNewUser() {
        // arrange
        UserDto dto = UserDto.builder()
                .email("noreply@baeldung.com")
                .phoneNumber("6301123345")
                .build();
        User toSave = User.builder()
                .email(dto.getEmail())
                .phoneNumber(dto.getPhoneNumber())
                .build();
        User saved = toSave.toBuilder()
                .id(12).build();
        UserDto expected = dto.toBuilder()
                .id(12).build();

        when(userRepository.save(toSave)).thenReturn(saved);

        // act
        UserDto result = userService.createNewUser(dto);

        // assert
        assertThat(result).isEqualTo(expected);
        verify(userRepository).save(toSave);
    }

    @Test
    public void testGetAllUsers() {
        // arrange
        User user = User.builder()
                .id(12)
                .email("noreply@baeldung.com")
                .phoneNumber("1231231234")
                .build();
        when(userRepository.findAll()).thenReturn(List.of(user));
        UserDto dto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .build();

        // act
        List<UserDto> result = userService.getAllUsers();

        // assert
        assertThat(result).isEqualTo(List.of(dto));
        verify(userRepository).findAll();
    }

    @Test
    public void testGetUserById() {
        // arrange
        Integer userId = 12;
        User user = User.builder()
                .id(userId)
                .email("noreply@baeldung.com")
                .phoneNumber("1231231234")
                .build();
        UserDto expected = UserDto.builder()
                .id(userId)
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // act
        Optional<UserDto> result = userService.getUserById(userId);

        // assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expected);
        verify(userRepository).findById(userId);
    }

    @Test
    public void testGetUserById_userNotFound_returnsEmptyOptional() {
        // arrange
        Integer userId = 13;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());


        // act
        Optional<UserDto> result = userService.getUserById(userId);

        // assert
        assertThat(result).isNotPresent();
        verify(userRepository).findById(userId);
    }

    @Test
    public void testDeleteUser() {
        // arrange
        Integer userId = 14;

        // act
        userService.deleteUser(userId);

        // assert
        verify(userRepository).deleteById(userId);
    }

    // test updating Phone Number

    @Test
    public void testUpdatePhoneNumber() {
        // arrange
        Integer userId = 14;
        PhoneNumberDto phoneNumber = PhoneNumberDto.builder()
                .phoneNumber("+16121231234")
                .build();
        User user = User.builder()
                .id(userId)
                .phoneNumber("+13121231234")
                .build();
        User expected = user.toBuilder()
                .phoneNumber(phoneNumber.getPhoneNumber())
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(expected)).thenReturn(expected);

        // act
        UserDto result = userService.updatePhoneNumber(userId, phoneNumber);

        // assert
        assertThat(result.getPhoneNumber()).isEqualTo(phoneNumber.getPhoneNumber());
        verify(userRepository).findById(userId);
        verify(userRepository).save(expected);
    }

    @Test
    public void testUpdatePhoneNumber_userNotFound_throws() {
        // arrange
        Integer userId = 13;
        PhoneNumberDto phoneNumber = PhoneNumberDto.builder()
                .phoneNumber("+16301231234")
                .build();
        when(userRepository.findById(userId)).thenThrow(UserNotFoundException.class);

        // assert
        assertThatThrownBy(() -> userService.updatePhoneNumber(userId, phoneNumber)).isInstanceOf(UserNotFoundException.class);
        verify(userRepository).findById(userId);
    }

    // testing Departures endpoints

    @Test
    public void testCreateNewDeparture() {
        // arrange
        Integer userId = 14;
        DepartureDto departure = DepartureDto.builder()
                .route(Route.UPN)
                .time(LocalTime.NOON)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        User user = User.builder()
                .id(userId)
                .email("noreply@baeldung.com")
                .phoneNumber("+16301231234")
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        Departure toSave = Departure.builder()
                .userId(userId)
                .route(Route.UPN)
                .time(LocalTime.NOON)
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.save(toSave)).thenReturn(toSave.toBuilder().id(144).build());

        // act
        DepartureDto result = userService.createNewDeparture(userId, departure);

        // assert
        assertThat(result).isEqualTo(departure.toBuilder().id(144).build());
        verify(userRepository).findById(userId);
        verify(departureRepository).save(toSave);
    }

    @Test
    public void testCreateNewDeparture_userNotFound_throws() {
        // arrange
        Integer userId = 13;
        DepartureDto departure = DepartureDto.builder()
                .route(Route.BNSF)
                .time(LocalTime.MIDNIGHT)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // act
        assertThatThrownBy(() -> userService.createNewDeparture(userId, departure))
                .isInstanceOf(UserNotFoundException.class);

        // assert
        verify(userRepository).findById(userId);
        verify(departureRepository, never()).save(any());
    }

    @Test
    public void testGetAllDeparturesWithUserId() {
        // arrange
        Departure departure = Departure.builder()
                .id(144)
                .userId(14)
                .route(Route.UPN)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        User user = User.builder()
                .id(14)
                .email("noreply@baeldung.com")
                .phoneNumber("+11231231234")
                .build();
        DepartureDto expected = DepartureDto.builder()
                .id(144)
                .route(Route.UPN)
                .time(departure.getTime())
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userRepository.findById(departure.getUserId())).thenReturn(Optional.of(user));
        when(departureRepository.findAllByUserId(departure.getUserId())).thenReturn(List.of(departure));

        // act
        List<DepartureDto> result = userService.getAllDeparturesWithUserId(departure.getUserId());

        // assert
        assertThat(result).isEqualTo(List.of(expected));
        verify(departureRepository).findAllByUserId(departure.getUserId());
    }

    @Test
    public void testGetAllDeparturesWithUserId_userNotFound_throws() {
        // arrange
        Integer userId = 13;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // act
        assertThatThrownBy(() -> userService.getAllDeparturesWithUserId(userId)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    public void testGetDepartureByIdAndUserId() {
        // arrange
        Integer userId = 17;
        Integer id = 177;
        Departure departure = Departure.builder()
                .id(id)
                .userId(userId)
                .route(Route.BNSF)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        DepartureDto expected = DepartureDto.builder()
                .id(id)
                .route(Route.BNSF)
                .time(departure.getTime())
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(departureRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(departure));

        // act
        Optional<DepartureDto> result = userService.getDepartureByIdAndUserId(id, userId);

        // assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(expected);
        verify(departureRepository).findByIdAndUserId(id, userId);
    }

    @Test
    public void testGetDepartureByIdAndUserId_notFound_returnEmptyOptional() {
        // arrange
        Integer userId = 15;
        Integer id = 155;
        when(departureRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.empty());

        // act
        Optional<DepartureDto> result = userService.getDepartureByIdAndUserId(id, userId);

        // assert
        assertThat(result).isNotPresent();
        verify(departureRepository).findByIdAndUserId(id, userId);
    }

    @Test
    public void testDeleteDeparture() {
        // arrange
        Integer userId = 17;
        Integer departureId = 177;
        Departure departure = Departure.builder()
                .id(departureId)
                .userId(userId)
                .route(Route.UPN)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        when(departureRepository.findByIdAndUserId(departureId, userId)).thenReturn(Optional.of(departure));

        // act
        userService.deleteDeparture(departureId, userId);

        // assert
        verify(departureRepository).findByIdAndUserId(departureId, userId);
        verify(departureRepository).delete(departure);
    }
}
