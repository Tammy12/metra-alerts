package com.example.metra_alerts.controller;

import com.example.metra_alerts.dto.DepartureDto;
import com.example.metra_alerts.dto.PhoneNumberDto;
import com.example.metra_alerts.dto.UserDto;
import com.example.metra_alerts.exception.UserNotFoundException;
import com.example.metra_alerts.model.*;
import com.example.metra_alerts.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerTests {
    @Autowired
    private TestRestTemplate testRestTemplate;
    @MockitoBean
    private UserService userService;

    @Test
    public void testCreateNewUser() {
        // arrange
        UserDto dto = UserDto.builder()
                .phoneNumber("+13121231234")
                .email("noreply@baeldung.com")
                .build();
        UserDto createdDto = dto.toBuilder().id(13).build();
        when(userService.createNewUser(dto)).thenReturn(createdDto);

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(createdDto);
        verify(userService).createNewUser(dto);
    }

    @Test
    public void testCreateNewUser_invalidPhoneNumber_statusBadRequest() {
        // arrange
        UserDto dto = UserDto.builder()
                .email("noreply@baeldung.com")
                .phoneNumber("6301231234")
                .build();

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewUser(any());
    }

    @Test
    public void testCreateNewUser_invalidEmail_statusBadRequest() {
        // arrange
        UserDto dto = UserDto.builder()
                .email("huh")
                .phoneNumber("+16301231234")
                .build();

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewUser(any());
    }

    @Test
    public void testCreateNewUser_missingPhoneNumber_statusBadRequest() {
        // arrange
        UserDto dto = UserDto.builder()
                .email("noreply@baeldung.com")
                .build();

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewUser(any());
    }

    @Test
    public void testCreateNewUser_missingEmail_statusBadRequest() {
        // arrange
        UserDto dto = UserDto.builder()
                .phoneNumber("+16301231234")
                .build();

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewUser(any());
    }

    @Test
    public void testGetAllUsers() {
        // arrange
        UserDto dto = UserDto.builder()
                .id(12)
                .email("noreply@baeldung.com")
                .phoneNumber("3121231234")
                .build();
        when(userService.getAllUsers()).thenReturn(List.of(dto));

        // act
        ResponseEntity<List<UserDto>> response = testRestTemplate.exchange("/users", HttpMethod.GET, null, new ParameterizedTypeReference<List<UserDto>>() {
        });

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of(dto));
        verify(userService).getAllUsers();
    }

    @Test
    public void testGetUserById() {
        // arrange
        UserDto userDto = UserDto.builder()
                .id(14)
                .email("noreply@baeldung.com")
                .phoneNumber("3121231234")
                .build();
        when(userService.getUserById(userDto.getId())).thenReturn(Optional.of(userDto));

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}").build(Map.of("id", userDto.getId()));
        ResponseEntity<UserDto> response = testRestTemplate.getForEntity(url, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(userDto);
        verify(userService).getUserById(userDto.getId());
    }

    @Test
    public void testGetUserById_userNotFound_statusNotFound() {
        // arrange
        Integer userId = 13;
        when(userService.getUserById(userId)).thenReturn(Optional.empty());

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}").build(Map.of("id", userId));
        ResponseEntity<UserDto> response = testRestTemplate.getForEntity(url, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userService).getUserById(userId);
    }

    @Test
    public void testDeleteUser() {
        // arrange
        Integer userId = 14;
        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}").build(Map.of("id", userId));
        testRestTemplate.delete(url);

        // assert
        verify(userService).deleteUser(userId);
    }

    // testing phone number endpoint

    @Test
    public void testUpdatePhoneNumber() {
        // arrange
        Integer userId = 14;
        PhoneNumberDto phone = PhoneNumberDto.builder()
                .phoneNumber("+16301231234")
                .build();
        UserDto expected = UserDto.builder()
                .id(userId)
                .phoneNumber(phone.getPhoneNumber())
                .build();
        when(userService.updatePhoneNumber(userId, phone)).thenReturn(expected);

        // act

        URI url = UriComponentsBuilder.fromPath("/users/{id}/phone-number").build(Map.of("id", userId));
        HttpEntity<PhoneNumberDto> entity = new HttpEntity<>(phone);
        ResponseEntity<UserDto> response = testRestTemplate.exchange(url, HttpMethod.PATCH, entity, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
        verify(userService).updatePhoneNumber(userId, phone);
    }

    @Test
    public void testUpdatePhoneNumber_exception_statusNotFound() {
        // arrange
        Integer userId = 13;
        PhoneNumberDto phoneNumber = PhoneNumberDto.builder()
                .phoneNumber("+13121231234")
                .build();
        when(userService.updatePhoneNumber(userId, phoneNumber)).thenThrow(UserNotFoundException.class);

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/phone-number").build(Map.of("id", userId));
        HttpEntity<PhoneNumberDto> entity = new HttpEntity<>(phoneNumber);
        ResponseEntity<UserDto> response = testRestTemplate.exchange(url, HttpMethod.PATCH, entity, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userService).updatePhoneNumber(userId, phoneNumber);
    }

    @Test
    public void testUpdatePhoneNumber_badPhoneFormat_statusBadRequest() {
        // arrange
        Integer userId = 14;
        PhoneNumberDto phone = PhoneNumberDto.builder()
                .phoneNumber("6301231234")
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/phone-number").build(Map.of("id", userId));
        HttpEntity<PhoneNumberDto> entity = new HttpEntity<>(phone);
        ResponseEntity<UserDto> response = testRestTemplate.exchange(url, HttpMethod.PATCH, entity, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).updatePhoneNumber(any(), any());
    }

    // testing departures endpoints

    @Test
    public void testCreateNewDeparture() {
        // arrange
        Integer userId = 14;
        Integer departureId = 144;
        Map<String, Object> dto = Map.of(
                "id", 177,
                "route", "UPN",
                "time", "06:55",
                "timeZone", "America/Chicago"
        );
        DepartureDto departureDto = DepartureDto.builder()
                .route(Route.UPN)
                .time(LocalTime.of(6, 55))
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userService.createNewDeparture(userId, departureDto))
                .thenReturn(departureDto.toBuilder().id(departureId).build());

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(dto);
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange(url, HttpMethod.POST, entity, new ParameterizedTypeReference<Map<String, Object>>() {});

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().get("timeZone")).isEqualTo("America/Chicago");
        assertThat(response.getBody().get("route")).isEqualTo("UPN");
        assertThat(response.getBody().get("time")).isEqualTo("06:55");
        assertThat(response.getBody().get("id")).isEqualTo(144);
        verify(userService).createNewDeparture(userId, departureDto);
    }

    @Test
    public void testCreateNewDeparture_userNotFound_statusNotFound() {
        // arrange
        Integer userId = 13;
        Map<String, Object> requestBody = Map.of(
                "route", "BNSF",
                "time", "22:59",
                "timeZone", "America/Chicago"
        );
        DepartureDto departureDto = DepartureDto.builder()
                .route(Route.BNSF)
                .time(LocalTime.of(22, 59))
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userService.createNewDeparture(userId, departureDto)).thenThrow(new UserNotFoundException());

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<DepartureDto> response = testRestTemplate.postForEntity(url, requestBody, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userService).createNewDeparture(userId, departureDto);
    }

    @Test
    public void testCreateNewDeparture_invalidTimeZone_statusBadRequest() {
        // arrange
        Integer userId = 12;
        Integer departureId = 122;
        Map<String, Object> obj = Map.of(
                "id", departureId,
                "route", "UPN",
                "time", "02:35",
                "timeZone", "Americas/Chicaga"
        );

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<DepartureDto> response = testRestTemplate.postForEntity(url, obj, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewDeparture(any(), any());
    }

    @Test
    public void testCreateNewDeparture_invalidRoute_statusBadRequest() {
        // arrange
        Integer userId = 17;
        Map<String, Object> requestBody = Map.of(
                "route", "BNSFS",
                "time", "12:12",
                "timeZone", "America/Chicago"
        );

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<DepartureDto> response = testRestTemplate.postForEntity(url, requestBody, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewDeparture(any(), any());
    }

    @Test
    public void testCreateNewDeparture_missingTime_statusBadRequest() throws JsonProcessingException {
        // arrange
        Integer userId = 14;
        Map<String, Object> requestBody = Map.of(
                "route", "BNSF",
                "timeZone", "America/Chicago"
        );

//        MappingJackson2HttpMessageConverter messageConverter = (MappingJackson2HttpMessageConverter) testRestTemplate.getRestTemplate()
//                .getMessageConverters()
//                .stream()
//                .filter(converter -> converter instanceof MappingJackson2HttpMessageConverter)
//                .findFirst()
//                .orElseThrow();
//
//        System.out.println(LocalTime.NOON.format(DateTimeFormatter.ofPattern("HH:mm")));
//
//
//        System.out.println(messageConverter.getObjectMapper().writeValueAsString(requestBody));

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<String> response = testRestTemplate.postForEntity(url, requestBody, String.class);

        // assert
//        System.out.println(response.getStatusCode());
//        System.out.println(response.getBody());
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewDeparture(any(), any());
    }

    @Test
    public void testCreateNewDeparture_invalidTime_statusBadRequest() {
        // arrange
        Integer userId = 14;
        Map<String, Object> dto = Map.of(
                "route", "UPN",
                "time", "9:15",
                "timeZone", "America/Chicago"
        );

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<DepartureDto> response = testRestTemplate.postForEntity(url, dto, DepartureDto.class);
        System.out.println(response.getBody());

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(userService, never()).createNewDeparture(any(), any());
    }

    @Test
    public void testGetAllDepartures() {
        // arrange
        Integer userId = 12;
        DepartureDto dto = DepartureDto.builder()
                .id(122)
                .route(Route.UPN)
                .time(LocalTime.NOON)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userService.getAllDeparturesWithUserId(userId)).thenReturn(List.of(dto));

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<List<DepartureDto>> response = testRestTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<DepartureDto>>() {
        });

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of(dto));
        verify(userService).getAllDeparturesWithUserId(userId);
    }

    @Test
    public void testGetAllDepartures_userIdNotFound_statusNotFound() {
        // arrange
        Integer userId = 13;
        when(userService.getAllDeparturesWithUserId(userId)).thenThrow(UserNotFoundException.class);

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<?> response = testRestTemplate.exchange(url, HttpMethod.GET, null, String.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userService).getAllDeparturesWithUserId(userId);
    }

    @Test
    public void testGetDepartureById() {
        // arrange
        Integer userId = 12;
        Integer departureId = 122;
        DepartureDto dto = DepartureDto.builder()
                .id(departureId)
                .route(Route.UPN)
                .time(LocalTime.MIDNIGHT)
                .timeZone(ZoneId.of("America/Chicago"))
                .build();
        when(userService.getDepartureByIdAndUserId(departureId, userId)).thenReturn(Optional.of(dto));

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures/{departureId}").build(Map.of("id", userId, "departureId", departureId));
        ResponseEntity<DepartureDto> response = testRestTemplate.getForEntity(url, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
        verify(userService).getDepartureByIdAndUserId(departureId, userId);
    }

    @Test
    public void testGetDepartureById_notFound_statusNotFound() {
        // arrange
        Integer userId = 17;
        Integer departureId = 177;
        when(userService.getDepartureByIdAndUserId(departureId, userId)).thenReturn(Optional.empty());

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures/{departureId}").build(Map.of("id", userId, "departureId", departureId));
        ResponseEntity<DepartureDto> response = testRestTemplate.getForEntity(url, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        verify(userService).getDepartureByIdAndUserId(departureId, userId);
    }

    @Test
    public void testDeleteDeparture() {
        // arrange
        Integer userId = 0;
        Integer departureId = 1;

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures/{departureId}").build(Map.of("id", userId, "departureId", departureId));
        testRestTemplate.delete(url);

        // assert
        verify(userService).deleteDeparture(departureId, userId);
    }
}
