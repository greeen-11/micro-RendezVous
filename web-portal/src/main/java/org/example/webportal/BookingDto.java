package org.example.webportal;


import lombok.Data;

@Data
public class BookingDto {
    private Long id;
    private Long serviceId;
    private Long userId;
    private String date;
    private String startTime;
    private String status;
}
