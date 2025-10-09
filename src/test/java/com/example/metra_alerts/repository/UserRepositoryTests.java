package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import com.example.metra_alerts.model.Route;
import com.example.metra_alerts.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserRepositoryTests {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DepartureRepository departureRepository;

    @Test
    public void testSave() {
        // arrange
        User user = User.builder()
                .phoneNumber("3124567890")
                .email("brownbear@example.com")
                .build();

        // act
        User newUser = userRepository.save(user);

        // assert
        Optional<User> found = userRepository.findById(newUser.getId());
        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(user);
    }

    @Test
    public void testSave_idAlreadyExists() {
        // arrange
        User user = User.builder()
                .phoneNumber("6301231234")
                .email("redbird@example.com")
                .build();
        User savedUser = userRepository.save(user);

        Optional<User> found = userRepository.findById(savedUser.getId());
        assertThat(found).isPresent();

        User updatedUserInfo = User.builder()
                .id(savedUser.getId())
                .phoneNumber("6121231234")
                .email("yellowduck@example.com")
                .build();

        // act
        userRepository.save(updatedUserInfo);

        // assert
        Optional<User> result = userRepository.findById(savedUser.getId());
        assertThat(result).isPresent();
        assertThat(result.get().getPhoneNumber()).isEqualTo("6121231234");
        assertThat(result.get().getEmail()).isEqualTo("yellowduck@example.com");
    }

    @Test
    public void testDeleteById() {
        // arrange
        User user = User.builder()
                .phoneNumber("3121234567")
                .email("greenfrog@example.com")
                .build();
        User newUser = userRepository.save(user);

        // act
        userRepository.deleteById(newUser.getId());

        // assert
        Optional<User> found = userRepository.findById(newUser.getId());
        assertThat(found).isNotPresent();
    }

    @Test
    public void testDeleteById_cascadingDelete() {
        // arrange
        User user = User.builder()
                .phoneNumber("6301231234")
                .email("purplecat@example.com")
                .build();
        User newUser = userRepository.save(user);
        Departure departure1 = Departure.builder()
                .route(Route.BNSF)
                .userId(newUser.getId())
                .time(LocalTime.NOON)
                .timeZone("America/Phoenix")
                .alerted(false)
                .build();
        Departure departure2 = Departure.builder()
                .userId(newUser.getId())
                .route(Route.UPN)
                .time(LocalTime.MIDNIGHT)
                .timeZone("America/Chicago")
                .alerted(false)
                .build();
        departure1 = departureRepository.save(departure1);
        departure2 = departureRepository.save(departure2);

        Optional<Departure> found1 = departureRepository.findById(departure1.getId());
        Optional<Departure> found2 = departureRepository.findById(departure2.getId());

        assertThat(found1).isPresent();
        assertThat(found2).isPresent();

        // act
        userRepository.deleteById(newUser.getId());

        // assert
        Optional<Departure> result1 = departureRepository.findById(departure1.getId());
        Optional<Departure> result2 = departureRepository.findById(departure2.getId());
        assertThat(result1).isNotPresent();
        assertThat(result2).isNotPresent();
    }
}
