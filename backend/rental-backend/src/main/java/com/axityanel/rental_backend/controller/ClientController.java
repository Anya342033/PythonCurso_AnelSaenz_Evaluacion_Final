package com.axityanel.rental_backend.controller;

import com.axityanel.rental_backend.entity.Client;
import com.axityanel.rental_backend.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientRepository clientRepository;

    @GetMapping
    public List<Client> getAll() {
        return clientRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Client> create(@RequestBody Client client) {
        return ResponseEntity.ok(clientRepository.save(client));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Client> update(@PathVariable Integer id, @RequestBody Client updated) {
        return clientRepository.findById(id).map(client -> {
            client.setFullName(updated.getFullName());
            client.setAddress(updated.getAddress());
            client.setBirthDate(updated.getBirthDate());
            client.setPhone(updated.getPhone());
            return ResponseEntity.ok(clientRepository.save(client));
        }).orElse(ResponseEntity.notFound().build());
    }
}
