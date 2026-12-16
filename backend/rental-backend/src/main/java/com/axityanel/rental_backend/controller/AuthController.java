package com.axityanel.rental_backend.controller;

import com.axityanel.rental_backend.entity.Employee;
import com.axityanel.rental_backend.repository.EmployeeRepository;
import com.axityanel.rental_backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String employeeNumber = credentials.get("employeeNumber");
        String password = credentials.get("password");

        Employee employee = employeeRepository.findByEmployeeNumber(employeeNumber).orElse(null);

        if (employee == null || !passwordEncoder.matches(password, employee.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }

        String token = jwtUtil.generateToken(employee.getEmployeeNumber(), employee.getRole());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "employeeId", employee.getId(),
                "fullName", employee.getFullName(),
                "role", employee.getRole()
        ));
    }
}
