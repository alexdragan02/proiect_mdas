package com.example.backendmdas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSpot {
    private Long id;
    private String number;
    private String status; // available, occupied, reserved, maintenance
    private String vehicle;
}