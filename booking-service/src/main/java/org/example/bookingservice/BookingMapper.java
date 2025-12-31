package org.example.bookingservice;

public class BookingMapper {

    public static BookingDto toDto(BookingEntity entity) {
        if (entity == null) return null;
        return BookingDto.builder()
                .id(entity.getId())
                .serviceId(entity.getServiceId())
                .userId(entity.getUserId())
                .date(entity.getDate())
                .startTime(entity.getStartTime())
                .status(entity.getStatus())
                .build();
    }

    public static BookingEntity toEntity(BookingDto dto) {
        if (dto == null) return null;
        return BookingEntity.builder()
                .id(dto.getId())
                .serviceId(dto.getServiceId())
                .userId(dto.getUserId())
                .date(dto.getDate())
                .startTime(dto.getStartTime())
                .status(dto.getStatus())
                .build();
    }
}

