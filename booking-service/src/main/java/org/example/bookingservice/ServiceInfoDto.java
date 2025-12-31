package org.example.bookingservice;


import lombok.Data;

@Data
public class ServiceInfoDto {
    private Long id;
    private String name;
    private String category;
    private Integer slotDurationMinutes;
    private Integer capacity;
}