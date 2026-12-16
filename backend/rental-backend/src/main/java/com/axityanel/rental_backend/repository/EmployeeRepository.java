package com.axityanel.rental_backend.repository;

import com.axityanel.rental_backend.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByEmployeeNumber(String employeeNumber);
}
