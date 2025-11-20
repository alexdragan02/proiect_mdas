package com.example.backendmdas.service;

import com.example.backendmdas.model.Vehicle;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehicleService {

    private static final String FILE_NAME = "vehicles.json";
    private final FileStorageService fileStorage;

    public VehicleService(FileStorageService fileStorage) {
        this.fileStorage = fileStorage;
        initializeDefaultData();
    }

    private void initializeDefaultData() {
        List<Vehicle> vehicles = getAll();
        if (vehicles.isEmpty()) {
            System.out.println("🚀 Inițializare date vehicles...");
            vehicles.add(new Vehicle(1L, "B-123-ABC", "Popescu Ion", "Dacia", "Logan", "#0000FF", "Albastru", true));
            vehicles.add(new Vehicle(2L, "B-456-XYZ", "Ionescu Maria", "VW", "Golf", "#FF0000", "Roșu", false));
            vehicles.add(new Vehicle(3L, "B-789-DEF", "Vasilescu Andrei", "BMW", "X5", "#000000", "Negru", true));
            vehicles.add(new Vehicle(4L, "B-321-GHI", "Georgescu Elena", "Audi", "A4", "#C0C0C0", "Argintiu", true));
            vehicles.add(new Vehicle(5L, "B-654-JKL", "Marinescu Dan", "Mercedes", "C-Class", "#FFFFFF", "Alb", false));
            vehicles.add(new Vehicle(6L, "B-987-MNO", "Dumitrescu Ana", "Renault", "Clio", "#808080", "Gri", true));
            vehicles.add(new Vehicle(7L, "B-147-PQR", "Stoica Victor", "Ford", "Focus", "#008000", "Verde", false));
            vehicles.add(new Vehicle(8L, "B-258-STU", "Constantinescu Laura", "Toyota", "Corolla", "#964B00", "Maro", true));
            fileStorage.saveToFile(FILE_NAME, vehicles);
        }
    }

    public List<Vehicle> getAll() {
        return fileStorage.loadFromFile(FILE_NAME, new TypeReference<>() {});
    }

    public Vehicle getById(Long id) {
        return fileStorage.findById(getAll(), id, Vehicle::getId);
    }

    public Vehicle getByPlate(String plate) {
        return getAll().stream()
                .filter(v -> v.getPlate().equalsIgnoreCase(plate))
                .findFirst()
                .orElse(null);
    }

    public Vehicle create(Vehicle vehicle) {
        List<Vehicle> vehicles = getAll();
        Long newId = fileStorage.getNextId(vehicles, Vehicle::getId);
        vehicle.setId(newId);
        vehicles.add(vehicle);
        fileStorage.saveToFile(FILE_NAME, vehicles);
        System.out.println("✅ Creat vehicul: " + vehicle.getPlate());
        return vehicle;
    }

    public Vehicle update(Long id, Vehicle updatedVehicle) {
        List<Vehicle> vehicles = getAll();
        for (int i = 0; i < vehicles.size(); i++) {
            if (vehicles.get(i).getId().equals(id)) {
                updatedVehicle.setId(id);
                vehicles.set(i, updatedVehicle);
                fileStorage.saveToFile(FILE_NAME, vehicles);
                System.out.println("✅ Actualizat vehicul: " + updatedVehicle.getPlate());
                return updatedVehicle;
            }
        }
        return null;
    }

    public boolean delete(Long id) {
        List<Vehicle> vehicles = getAll();
        boolean removed = vehicles.removeIf(v -> v.getId().equals(id));
        if (removed) {
            fileStorage.saveToFile(FILE_NAME, vehicles);
            System.out.println("✅ Șters vehicul cu id: " + id);
        }
        return removed;
    }

    public Vehicle updateParkingStatus(Long id, boolean inParking) {
        List<Vehicle> vehicles = getAll();
        for (int i = 0; i < vehicles.size(); i++) {
            if (vehicles.get(i).getId().equals(id)) {
                Vehicle vehicle = vehicles.get(i);
                vehicle.setInParking(inParking);
                vehicles.set(i, vehicle);
                fileStorage.saveToFile(FILE_NAME, vehicles);
                System.out.println("✅ Actualizat status parcare vehicul: " + vehicle.getPlate() + " -> " + inParking);
                return vehicle;
            }
        }
        return null;
    }
}