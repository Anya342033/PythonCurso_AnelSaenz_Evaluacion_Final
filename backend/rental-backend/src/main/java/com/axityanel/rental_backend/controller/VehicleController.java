package com.axityanel.rental_backend.controller;

import com.axityanel.rental_backend.entity.Category;
import com.axityanel.rental_backend.entity.Vehicle;
import com.axityanel.rental_backend.repository.CategoryRepository;
import com.axityanel.rental_backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleRepository vehicleRepository;
    private final CategoryRepository categoryRepository;

    @GetMapping("/categories")
    public List<Category> getCategories() {
        return categoryRepository.findAll();
    }

    @GetMapping("/vehicles")
    public List<Vehicle> getVehicles(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return vehicleRepository.findByStatus(status);
        }
        return vehicleRepository.findAll();
    }

    @PostMapping("/vehicles")
    public ResponseEntity<Vehicle> createVehicle(@RequestBody Vehicle vehicle) {
        if (vehicle.getStatus() == null) {
            vehicle.setStatus("AVAILABLE");
        }
        return ResponseEntity.ok(vehicleRepository.save(vehicle));
    }

    @PatchMapping("/vehicles/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Integer id, @RequestBody Map<String, String> body) {
        return vehicleRepository.findById(id).map(vehicle -> {
            vehicle.setStatus(body.get("status"));
            return ResponseEntity.ok(vehicleRepository.save(vehicle));
        }).orElse(ResponseEntity.notFound().build());
    }
}
