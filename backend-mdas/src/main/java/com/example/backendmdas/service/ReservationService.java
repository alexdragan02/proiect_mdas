package com.example.backendmdas.service;

import com.example.backendmdas.model.Reservation;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final String FILE_NAME = "reservations.json";
    private final FileStorageService fileStorage;

    public ReservationService(FileStorageService fileStorage) {
        this.fileStorage = fileStorage;
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        List<Reservation> reservations = getAll();
        if (reservations.isEmpty()) {
            reservations.add(new Reservation(1L, "B-123-ABC", "A-02", "Popescu Ion",
                    "18.11.2025", "08:00", "18.11.2025", "18:00", "active"));
            reservations.add(new Reservation(2L, "B-789-DEF", "A-06", "Vasilescu Andrei",
                    "18.11.2025", "09:30", "18.11.2025", "17:00", "active"));
            reservations.add(new Reservation(3L, "B-321-GHI", "A-04", "Georgescu Elena",
                    "19.11.2025", "07:00", "19.11.2025", "16:00", "pending"));
            reservations.add(new Reservation(4L, "B-987-MNO", "B-12", "Dumitrescu Ana",
                    "18.11.2025", "10:00", "18.11.2025", "14:00", "active"));
            reservations.add(new Reservation(5L, "B-456-XYZ", "C-05", "Ionescu Maria",
                    "17.11.2025", "08:00", "17.11.2025", "18:00", "completed"));
            reservations.add(new Reservation(6L, "B-147-PQR", "D-08", "Stoica Victor",
                    "16.11.2025", "12:00", "16.11.2025", "20:00", "cancelled"));
            fileStorage.saveToFile(FILE_NAME, reservations);
        }
    }

    public List<Reservation> getAll() {
        return fileStorage.loadFromFile(FILE_NAME, new TypeReference<>() {});
    }

    public List<Reservation> getByStatus(String status) {
        return getAll().stream()
                .filter(r -> r.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public List<Reservation> getByVehicle(String vehiclePlate) {
        return getAll().stream()
                .filter(r -> r.getVehicle().equalsIgnoreCase(vehiclePlate))
                .collect(Collectors.toList());
    }

    public Reservation getById(Long id) {
        return fileStorage.findById(getAll(), id, Reservation::getId);
    }

    public Reservation create(Reservation reservation) {
        List<Reservation> reservations = getAll();
        Long newId = fileStorage.getNextId(reservations, Reservation::getId);
        reservation.setId(newId);
        reservations.add(reservation);
        fileStorage.saveToFile(FILE_NAME, reservations);
        return reservation;
    }

    public Reservation update(Long id, Reservation updatedReservation) {
        List<Reservation> reservations = getAll();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getId().equals(id)) {
                updatedReservation.setId(id);
                reservations.set(i, updatedReservation);
                fileStorage.saveToFile(FILE_NAME, reservations);
                return updatedReservation;
            }
        }
        return null;
    }

    public boolean delete(Long id) {
        List<Reservation> reservations = getAll();
        boolean removed = reservations.removeIf(r -> r.getId().equals(id));
        if (removed) {
            fileStorage.saveToFile(FILE_NAME, reservations);
        }
        return removed;
    }

    public Reservation updateStatus(Long id, String status) {
        List<Reservation> reservations = getAll();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getId().equals(id)) {
                Reservation reservation = reservations.get(i);
                reservation.setStatus(status);
                reservations.set(i, reservation);
                fileStorage.saveToFile(FILE_NAME, reservations);
                return reservation;
            }
        }
        return null;
    }
}