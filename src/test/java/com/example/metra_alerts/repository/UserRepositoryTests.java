package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class UserRepositoryTests {
    @Autowired
    private UserRepository userRepository;

    @Test
    public void testSave() {
        // arrange
        User user = User.builder()
                .phoneNumber("3124567890")
                .build();

        // act
        User newUser = userRepository.save(user);

        // assert
        Optional<User> found = userRepository.findById(newUser.getId());
        assertThat(found).isPresent();
        assertThat(found.get()).isEqualTo(user);
    }
}
