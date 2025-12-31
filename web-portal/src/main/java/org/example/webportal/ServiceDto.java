package org.example.webportal;


import lombok.Data;

@Data
public class ServiceDto {
    private Long id;
    private String name;
    private String category;
    private Integer slotDurationMinutes;
    private Integer capacity;
}
