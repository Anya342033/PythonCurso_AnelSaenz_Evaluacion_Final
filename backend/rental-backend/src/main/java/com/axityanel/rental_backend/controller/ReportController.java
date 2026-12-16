package com.axityanel.rental_backend.controller;

import com.axityanel.rental_backend.entity.Rental;
import com.axityanel.rental_backend.entity.Vehicle;
import com.axityanel.rental_backend.repository.RentalRepository;
import com.axityanel.rental_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final VehicleRepository vehicleRepository;
    private final RentalRepository rentalRepository;

    @GetMapping("/available-vehicles")
    public List<Vehicle> getAvailableVehicles() {
        return vehicleRepository.findByStatus("AVAILABLE");
    }

    @GetMapping("/active-rentals")
    public List<Rental> getActiveRentals() {
        return rentalRepository.findByStatus("ACTIVE");
    }

    @GetMapping("/client-history/{clientId}")
    public List<Rental> getClientHistory(@PathVariable Integer clientId) {
        return rentalRepository.findByClientId(clientId);
    }
}
