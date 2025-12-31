package org.example.servicedirectoryservice;

public class ServiceMapper {

    public static ServiceDto toDto(ServiceEntity entity) {
        if (entity == null) return null;
        return ServiceDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .category(entity.getCategory())
                .slotDurationMinutes(entity.getSlotDurationMinutes())
                .capacity(entity.getCapacity())
                .build();
    }

    public static ServiceEntity toEntity(ServiceDto dto) {
        if (dto == null) return null;
        return ServiceEntity.builder()
                .id(dto.getId())
                .name(dto.getName())
                .category(dto.getCategory())
                .slotDurationMinutes(dto.getSlotDurationMinutes())
                .capacity(dto.getCapacity())
                .build();
    }
}