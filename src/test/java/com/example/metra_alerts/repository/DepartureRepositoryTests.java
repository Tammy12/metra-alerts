package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.Route;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class DepartureRepositoryTests {
    @Autowired
    private DepartureRepository departureRepository;

    @Test
    public void testSave() {
        // arrange
        Departure departure = Departure.builder()
                .route(Route.UPN)
                .time(LocalTime.now())
                .timeZone("America/Chicago")
                .currentAlert(false)
                .build();

        // act
        Departure newDeparture = departureRepository.save(departure);

        // assert
        Optional<Departure> found = departureRepository.findById(newDeparture.getId());
        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(departure); // comment: how to handle different db time precision?
    }
}
