package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.webservices.client.MockWebServiceServerAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
public class DepartureRepositoryTests {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartureRepository departureRepository;

    @AfterEach
    public void afterEach() {
        // Because we use cascade delete, this deletes both users and departures
        userRepository.deleteAll();
    }

    @Test
    public void testSave_noUser_throws() {
        // arrange
        Departure departure = Departure.builder()
                .userId(13)
                .route(Route.RI)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();

        // assert
        assertThatThrownBy(() -> departureRepository.save(departure)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    public void testSave() {
        // arrange
        User user = User.builder()
                .phoneNumber("+11231231234")
                .email("brownbear@example.com")
                .build();
        User newUser = userRepository.save(user);

        Departure departure = Departure.builder()
                .userId(newUser.getId())
                .route(Route.UPN)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();

        // act
        Departure newDeparture = departureRepository.save(departure);

        // assert
        Optional<Departure> found = departureRepository.findById(newDeparture.getId());
        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(departure);
    }

    @Test
    public void testFindAllByUserId() {
        // arrange
        User user1 = User.builder()
                .phoneNumber("+16306600198")
                .email("redbird@example.com")
                .build();
        User user2 = User.builder()
                .phoneNumber("+13121231234")
                .email("bluehorse@example.com")
                .build();
        user1 = userRepository.save(user1);
        user2 = userRepository.save(user2);

        Departure departure1 = Departure.builder()
                .userId(user1.getId())
                .route(Route.UPN)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        Departure departure2 = Departure.builder()
                .userId(user2.getId())
                .route(Route.BNSF)
                .time(LocalTime.now().truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        Departure departure3 = Departure.builder()
                .userId(user2.getId())
                .route(Route.BNSF)
                .time(LocalTime.NOON.truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();

        departure1 = departureRepository.save(departure1);
        departure2 = departureRepository.save(departure2);
        departure3 = departureRepository.save(departure3);

        // act
        List<Departure> results1 = departureRepository.findAllByUserId(user1.getId());
        List<Departure> results2 = departureRepository.findAllByUserId(user2.getId());

        // assert
        assertThat(results2).containsOnly(departure2, departure3);
        assertThat(results1).containsOnly(departure1);
    }

    @Test
    public void testFindByIdAndUserId() {
        // arrange
        User user = User.builder()
                .phoneNumber("+13121231234")
                .email("whitedog@example.com")
                .build();
        user = userRepository.save(user);

        Departure departure1 = Departure.builder()
                .userId(user.getId())
                .route(Route.UPN)
                .time(LocalTime.of(14, 55).truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        Departure departure2 = Departure.builder()
                .userId(user.getId())
                .route(Route.BNSF)
                .time(LocalTime.NOON.truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        departure1 = departureRepository.save(departure1);
        departure2 = departureRepository.save(departure2);

        // act
        Optional<Departure> result = departureRepository.findByIdAndUserId(departure2.getId(), user.getId());

        // assert
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(departure2);
    }

    @Test
    public void testFindByIdAndUserId_userDoesNotExist_returnsEmpty() {
        // arrange
        User user = User.builder()
                .phoneNumber("+13121231234")
                .email("blacksheep@example.com")
                .build();
        user = userRepository.save(user);

        Departure departure = Departure.builder()
                .userId(user.getId())
                .route(Route.UPN)
                .time(LocalTime.of(14, 55).truncatedTo(ChronoUnit.MINUTES))
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        Departure dept1 = departureRepository.save(departure);

        // act
        Optional<Departure> result = departureRepository.findByIdAndUserId(dept1.getUserId(), 333);

        // assert
        assertThat(result).isNotPresent();
    }

    @Test
    public void testDelete() {
        // arrange
        User user = User.builder()
                .phoneNumber("+13121231234")
                .email("goldfish@example.com")
                .build();
        user = userRepository.save(user);
        Departure departure = Departure.builder()
                .userId(user.getId())
                .route(Route.UPN)
                .time(LocalTime.NOON)
                .timeZone("America/Chicago")
                .alerted(true)
                .build();
        departure = departureRepository.save(departure);
        Integer departureId = departure.getId();
        Optional<Departure> found = departureRepository.findById(departureId);
        assertThat(found).isPresent();

        // act
        departureRepository.delete(departure);

        // assert
        Optional<Departure> foundAgain = departureRepository.findById(departureId);
        assertThat(foundAgain).isNotPresent();
    }
}
