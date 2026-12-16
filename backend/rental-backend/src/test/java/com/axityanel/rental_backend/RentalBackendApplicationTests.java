package com.axityanel.rental_backend;

import com.axityanel.rental_backend.controller.RentalController;
import com.axityanel.rental_backend.entity.*;
import com.axityanel.rental_backend.repository.*;
import com.axityanel.rental_backend.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class RentalBackendApplicationTests {

    private RentalRepository rentalRepository;
    private VehicleRepository vehicleRepository;
    private ClientRepository clientRepository;
    private EmployeeRepository employeeRepository;
    private RentalController rentalController;

    @BeforeEach
    void setUp() {
        rentalRepository = Mockito.mock(RentalRepository.class);
        vehicleRepository = Mockito.mock(VehicleRepository.class);
        clientRepository = Mockito.mock(ClientRepository.class);
        employeeRepository = Mockito.mock(EmployeeRepository.class);
        rentalController = new RentalController(rentalRepository, vehicleRepository, clientRepository, employeeRepository);
    }

    @Test
    void testCreateRentalSuccess() {
        Category cat = new Category();
        cat.setId(1);
        cat.setDailyRate(new BigDecimal("500.00"));

        Vehicle vehicle = new Vehicle();
        vehicle.setId(1);
        vehicle.setStatus("AVAILABLE");
        vehicle.setCategory(cat);

        Client client = new Client();
        client.setId(1);

        Employee employee = new Employee();
        employee.setId(1);

        when(vehicleRepository.findById(1)).thenReturn(Optional.of(vehicle));
        when(clientRepository.findById(1)).thenReturn(Optional.of(client));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(i -> i.getArgument(0));

        Map<String, Object> payload = Map.of(
                "clientId", 1,
                "vehicleId", 1,
                "employeeId", 1,
                "startDate", "2026-12-20",
                "endDate", "2026-12-23"
        );

        ResponseEntity<?> response = rentalController.createRental(payload);
        assertEquals(200, response.getStatusCode().value());

        Rental created = (Rental) response.getBody();
        assertNotNull(created);
        assertEquals(new BigDecimal("1500.00"), created.getTotalAmount());
        assertEquals("RENTED", vehicle.getStatus());
    }

    @Test
    void testBlockRentalWhenVehicleInMaintenance() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(2);
        vehicle.setStatus("MAINTENANCE");

        when(vehicleRepository.findById(2)).thenReturn(Optional.of(vehicle));
        when(clientRepository.findById(1)).thenReturn(Optional.of(new Client()));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(new Employee()));

        Map<String, Object> payload = Map.of(
                "clientId", 1,
                "vehicleId", 2,
                "employeeId", 1,
                "startDate", "2026-12-20",
                "endDate", "2026-12-22"
        );

        ResponseEntity<?> response = rentalController.createRental(payload);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testJwtTokenGenerationAndValidation() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "ClaveSecretaSuperSeguraParaProyectoRentaVehiculosAxity2026!");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 3600000L);

        String token = jwtUtil.generateToken("EMP32901", "EMPLOYEE");
        assertTrue(jwtUtil.isTokenValid(token));
        assertEquals("EMP32901", jwtUtil.extractEmployeeNumber(token));
    }
}
