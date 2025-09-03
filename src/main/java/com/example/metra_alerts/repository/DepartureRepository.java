package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartureRepository extends JpaRepository<Departure, Integer> {
    // COMMENT: is it possible for the user to not exist here?
    List<Departure> findAllByUserId(Integer userId);

    // COMMENT: is it possible for the user to not exist here? How should we handle that?
    Optional<Departure> findByIdAndUserId(Integer id, Integer userId);
}
