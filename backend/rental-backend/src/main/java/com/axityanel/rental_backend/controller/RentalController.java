package com.axityanel.rental_backend.controller;

import com.axityanel.rental_backend.entity.*;
import com.axityanel.rental_backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    @GetMapping
    public List<Rental> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return rentalRepository.findByStatus(status);
        }
        return rentalRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createRental(@RequestBody Map<String, Object> payload) {
        Integer clientId = (Integer) payload.get("clientId");
        Integer vehicleId = (Integer) payload.get("vehicleId");
        Integer employeeId = (Integer) payload.get("employeeId");
        LocalDate startDate = LocalDate.parse((String) payload.get("startDate"));
        LocalDate endDate = LocalDate.parse((String) payload.get("endDate"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId).orElse(null);
        Client client = clientRepository.findById(clientId).orElse(null);
        Employee employee = employeeRepository.findById(employeeId).orElse(null);

        if (vehicle == null || client == null || employee == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Cliente, vehículo o empleado no encontrado"));
        }

        // Regla de negocio: bloquear renta si tiene fallas mecánicas o ya está rentado
        if (!"AVAILABLE".equals(vehicle.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "El vehículo no está disponible (Estado: " + vehicle.getStatus() + ")"));
        }

        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) days = 1;

        BigDecimal total = vehicle.getCategory().getDailyRate().multiply(BigDecimal.valueOf(days));

        Rental rental = new Rental();
        rental.setClient(client);
        rental.setVehicle(vehicle);
        rental.setEmployee(employee);
        rental.setStartDate(startDate);
        rental.setEndDate(endDate);
        rental.setTotalAmount(total);
        rental.setStatus("ACTIVE");

        vehicle.setStatus("RENTED");
        vehicleRepository.save(vehicle);

        return ResponseEntity.ok(rentalRepository.save(rental));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<?> returnVehicle(@PathVariable Integer id, @RequestBody Map<String, Object> payload) {
        return rentalRepository.findById(id).map(rental -> {
            if (!"ACTIVE".equals(rental.getStatus())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Esta renta ya fue finalizada"));
            }

            boolean hasMechanicalIssues = Boolean.TRUE.equals(payload.get("hasMechanicalIssues"));
            String notes = (String) payload.getOrDefault("returnNotes", "Sin observaciones");

            rental.setActualReturnDate(LocalDate.now());
            rental.setReturnNotes(notes);
            rental.setStatus("COMPLETED");

            Vehicle vehicle = rental.getVehicle();
            vehicle.setStatus(hasMechanicalIssues ? "MAINTENANCE" : "AVAILABLE");
            vehicleRepository.save(vehicle);

            return ResponseEntity.ok(rentalRepository.save(rental));
        }).orElse(ResponseEntity.notFound().build());
    }
}
