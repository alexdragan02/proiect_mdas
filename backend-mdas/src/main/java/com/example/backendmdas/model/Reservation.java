package com.example.backendmdas.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    private Long id;
    private String vehicle;
    private String spot;
    private String owner;
    private String startDate;
    private String startTime;
    private String endDate;
    private String endTime;
    private String status; // active, pending, completed, cancelled
}