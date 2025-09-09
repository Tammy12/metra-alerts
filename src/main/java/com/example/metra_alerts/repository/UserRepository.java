package com.example.metra_alerts.repository;

import com.example.metra_alerts.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
}
