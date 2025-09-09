package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.Departure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartureRepository extends JpaRepository<Departure, Integer> {
}
