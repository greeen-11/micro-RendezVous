package org.example.queueservice;

public class QueueEntryMapper {

    public static QueueEntryDto toDto(QueueEntryEntity entity) {
        if (entity == null) return null;
        return QueueEntryDto.builder()
                .id(entity.getId())
                .bookingId(entity.getBookingId())
                .serviceId(entity.getServiceId())
                .status(entity.getStatus())
                .date(entity.getDate())
                .arrivalTime(entity.getArrivalTime())
                .callTime(entity.getCallTime())
                .completionTime(entity.getCompletionTime())
                .build();
    }
}
