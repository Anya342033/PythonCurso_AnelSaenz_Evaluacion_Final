package com.axityanel.rental_backend.repository;

import com.axityanel.rental_backend.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Integer> {
}
