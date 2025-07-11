package com.example.metra_alerts.controller;

import com.example.metra_alerts.model.DepartureDto;
import com.example.metra_alerts.model.PhoneNumberDto;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.UserDto;
//import org.apache.commons.lang3.RandomUtils; // comment: why doesn't this work?
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.sql.Time;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerTests {
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    public void testCreateNewUser() {
        // arrange
        UserDto dto = UserDto.builder()
                .id(13)
                .phoneNumber("3121231234")
                .build();

        // act
        ResponseEntity<UserDto> response = testRestTemplate.postForEntity("/users", dto, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isNotEqualTo(dto.getId());
        assertThat(response.getBody().getPhoneNumber()).isEqualTo(dto.getPhoneNumber());
    }

    @Test
    public void testGetAllUsers() {
        // arrange
        UserDto dto = UserDto.builder()
                .id(12)
                .phoneNumber("3121231234")
                .build();

        // act
        ResponseEntity<List<UserDto>> response = testRestTemplate.exchange("/users", HttpMethod.GET, null, new ParameterizedTypeReference<List<UserDto>>() {
        });

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of(dto));
    }

    @Test
    public void testGetUserById() {
        // arrange
        UserDto userDto = UserDto.builder()
                .id(14)
                .phoneNumber("3121231234")
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}").build(Map.of("id", userDto.getId()));
        ResponseEntity<UserDto> response = testRestTemplate.getForEntity(url, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(userDto);
    }

    @Test
    public void testDeleteUser() {
        // arrange

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}").build(Map.of("id", 14));
        testRestTemplate.delete(url);

        // assert
    }

    // testing phone number endpoint

    @Test
    public void testUpdatePhoneNumber() {
        // arrange
        PhoneNumberDto phone = PhoneNumberDto.builder()
                .phoneNumber("6301231234")
                .build();

        UserDto expected = UserDto.builder()
                .id(14)
                .phoneNumber(phone.getPhoneNumber())
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/phone-number").build(Map.of("id", 14));
//        ResponseEntity<UserDto> response = testRestTemplate.patchForObject(url, phone, UserDto.class); // why doesn't this work?
        HttpEntity<PhoneNumberDto> entity = new HttpEntity<>(phone);
        ResponseEntity<UserDto> response = testRestTemplate.exchange(url, HttpMethod.PATCH, entity, UserDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expected);
    }

    // testing departures endpoints

    @Test
    public void testCreateNewDeparture() {
        // arrange
        DepartureDto dto = DepartureDto.builder()
                .id(14)
                .route(Route.UPN)
                .time(Time.valueOf(LocalTime.now()))
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", 14));
        ResponseEntity<DepartureDto> response = testRestTemplate.postForEntity(url, dto, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getId()).isNotEqualTo(dto.getId());
        assertThat(response.getBody().getRoute()).isEqualTo(dto.getRoute());
        assertThat(response.getBody().getTime()).isEqualTo(dto.getTime());
        assertThat(response.getBody().getCurrentAlert()).isFalse();
    }

    @Test
    public void testGetAllDepartures() {
        // arrange
        Integer userId = 12;
        DepartureDto dto = DepartureDto.builder()
                .id(122)
                .route(Route.UPN)
                .time(Time.valueOf(LocalTime.now()))
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures").build(Map.of("id", userId));
        ResponseEntity<List<DepartureDto>> response = testRestTemplate.exchange(url, HttpMethod.GET, null, new ParameterizedTypeReference<List<DepartureDto>>() {
        });

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(List.of(dto));
    }

    @Test
    public void testGetDepartureById() {
        // arrange
        Integer userId = 12;
        Integer departureId = 122;
        DepartureDto dto = DepartureDto.builder()
                .id(departureId)
                .route(Route.UPN)
                .time(Time.valueOf(LocalTime.MIDNIGHT))
                .build();

        // act
        URI url = UriComponentsBuilder.fromPath("/users/{id}/departures/{departureId}").build(Map.of("id", userId, "departureId", departureId));
        ResponseEntity<DepartureDto> response = testRestTemplate.getForEntity(url, DepartureDto.class);

        // assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(dto);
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
    }
}
