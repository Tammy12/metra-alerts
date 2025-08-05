package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartureRepository extends JpaRepository<Departure, Integer> {
    List<Departure> findAllByUserId(Integer userId);

    Optional<Departure> findByIdAndUserId(Integer id, Integer userId);
}
