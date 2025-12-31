package org.example.servicedirectoryservice;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceDto {

    private Long id;
    private String name;
    private String category;
    private Integer slotDurationMinutes;
    private Integer capacity;
}
