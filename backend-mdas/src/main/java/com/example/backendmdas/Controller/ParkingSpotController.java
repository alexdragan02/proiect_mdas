package com.example.backendmdas.Controller;

import com.example.backendmdas.model.ParkingSpot;
import com.example.backendmdas.service.ParkingSpotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/parking-spots")
@CrossOrigin(origins = "*")
public class ParkingSpotController {

    private final ParkingSpotService service;

    public ParkingSpotController(ParkingSpotService service) {
        this.service = service;
    }

    // GET ALL (cu filtrare opțională după status)
    @GetMapping
    public ResponseEntity<List<ParkingSpot>> getAll(@RequestParam(required = false) String status) {
        if (status != null && !status.isEmpty()) {
            return ResponseEntity.ok(service.getByStatus(status));
        }
        return ResponseEntity.ok(service.getAll());
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<ParkingSpot> getById(@PathVariable Long id) {
        ParkingSpot spot = service.getById(id);
        if (spot != null) {
            return ResponseEntity.ok(spot);
        }
        return ResponseEntity.notFound().build();
    }

    // CREATE
    @PostMapping
    public ResponseEntity<ParkingSpot> create(@RequestBody ParkingSpot spot) {
        return ResponseEntity.ok(service.create(spot));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<ParkingSpot> update(@PathVariable Long id, @RequestBody ParkingSpot spot) {
        ParkingSpot updated = service.update(id, spot);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // UPDATE STATUS (PATCH pentru update parțial)
    @PatchMapping("/{id}/status")
    public ResponseEntity<ParkingSpot> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        String status = statusUpdate.get("status");
        String vehicle = statusUpdate.get("vehicle");
        ParkingSpot updated = service.updateStatus(id, status, vehicle);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}