package com.example.backendmdas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Vehicle {
    private Long id;
    private String plate;
    private String owner;
    private String make;
    private String model;
    private String color;
    private String colorName;
    private Boolean inParking;
}