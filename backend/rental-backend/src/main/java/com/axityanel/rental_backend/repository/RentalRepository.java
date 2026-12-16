package com.axityanel.rental_backend.repository;

import com.axityanel.rental_backend.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentalRepository extends JpaRepository<Rental, Integer> {
    List<Rental> findByStatus(String status);
    List<Rental> findByClientId(Integer clientId);
}
