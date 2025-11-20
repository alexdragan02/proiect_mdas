package com.example.backendmdas.service;

import com.example.backendmdas.model.ParkingSpot;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingSpotService {

    private static final String FILE_NAME = "parking-spots.json";
    private final FileStorageService fileStorage;

    public ParkingSpotService(FileStorageService fileStorage) {
        this.fileStorage = fileStorage;
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        List<ParkingSpot> spots = getAll();
        if (spots.isEmpty()) {
            spots.add(new ParkingSpot(1L, "A-01", "available", null));
            spots.add(new ParkingSpot(2L, "A-02", "occupied", "B-123-ABC"));
            spots.add(new ParkingSpot(3L, "A-03", "occupied", "B-456-XYZ"));
            spots.add(new ParkingSpot(4L, "A-04", "reserved", null));
            spots.add(new ParkingSpot(5L, "A-05", "available", null));
            spots.add(new ParkingSpot(6L, "A-06", "occupied", "B-789-DEF"));
            spots.add(new ParkingSpot(7L, "A-07", "maintenance", null));
            spots.add(new ParkingSpot(8L, "A-08", "available", null));
            fileStorage.saveToFile(FILE_NAME, spots);
        }
    }

    public List<ParkingSpot> getAll() {
        return fileStorage.loadFromFile(FILE_NAME, new TypeReference<>() {});
    }

    public List<ParkingSpot> getByStatus(String status) {
        return getAll().stream()
                .filter(spot -> spot.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public ParkingSpot getById(Long id) {
        return fileStorage.findById(getAll(), id, ParkingSpot::getId);
    }

    public ParkingSpot create(ParkingSpot spot) {
        List<ParkingSpot> spots = getAll();
        Long newId = fileStorage.getNextId(spots, ParkingSpot::getId);
        spot.setId(newId);
        spots.add(spot);
        fileStorage.saveToFile(FILE_NAME, spots);
        return spot;
    }

    public ParkingSpot update(Long id, ParkingSpot updatedSpot) {
        List<ParkingSpot> spots = getAll();
        for (int i = 0; i < spots.size(); i++) {
            if (spots.get(i).getId().equals(id)) {
                updatedSpot.setId(id);
                spots.set(i, updatedSpot);
                fileStorage.saveToFile(FILE_NAME, spots);
                return updatedSpot;
            }
        }
        return null;
    }

    public boolean delete(Long id) {
        List<ParkingSpot> spots = getAll();
        boolean removed = spots.removeIf(spot -> spot.getId().equals(id));
        if (removed) {
            fileStorage.saveToFile(FILE_NAME, spots);
        }
        return removed;
    }

    public ParkingSpot updateStatus(Long id, String status, String vehicle) {
        List<ParkingSpot> spots = getAll();
        for (int i = 0; i < spots.size(); i++) {
            if (spots.get(i).getId().equals(id)) {
                ParkingSpot spot = spots.get(i);
                spot.setStatus(status);
                spot.setVehicle(vehicle);
                spots.set(i, spot);
                fileStorage.saveToFile(FILE_NAME, spots);
                return spot;
            }
        }
        return null;
    }
}