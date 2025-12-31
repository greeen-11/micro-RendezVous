package org.example.queueservice;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QueueService {

    private final QueueEntryRepository repository;
    private final RestTemplate restTemplate;

    @Value("${booking-service.base-url}")
    private String bookingServiceBaseUrl;

    public QueueEntryDto checkIn(Long bookingId) {
        if (bookingId == null) {
            throw new IllegalArgumentException("Booking id is required");
        }

        repository.findFirstByBookingIdOrderByArrivalTimeDesc(bookingId)
                .filter(entry -> "WAITING".equals(entry.getStatus()) || "CALLED".equals(entry.getStatus()))
                .ifPresent(entry -> {
                    throw new IllegalStateException("Booking already checked in");
                });

        // 1) Vérifier que le booking existe dans booking-service
        String url = bookingServiceBaseUrl + "/bookings/" + bookingId;

        BookingInfoDto booking;
        try {
            ResponseEntity<BookingInfoDto> response =
                    restTemplate.getForEntity(url, BookingInfoDto.class);
            booking = response.getBody();
        } catch (HttpClientErrorException.NotFound e) {
            throw new IllegalArgumentException("Booking not found with id " + bookingId);
        }

        if (booking == null) {
            throw new IllegalArgumentException("Booking not found with id " + bookingId);
        }

        // Option simple : on prend la date du booking
        LocalDate date = booking.getDate();
        if (date == null) {
            throw new IllegalArgumentException("Booking date is required for check-in");
        }
        LocalDateTime now = LocalDateTime.now();

        QueueEntryEntity entry = QueueEntryEntity.builder()
                .bookingId(bookingId)
                .serviceId(booking.getServiceId())
                .status("WAITING")
                .date(date)
                .arrivalTime(now)
                .build();

        QueueEntryEntity saved = repository.save(entry);
        return QueueEntryMapper.toDto(saved);
    }

    public List<QueueEntryDto> getQueueForService(Long serviceId, String status) {
        String effectiveStatus = (status != null) ? status : "WAITING";

        return repository.findByServiceIdAndStatusOrderByArrivalTimeAsc(serviceId, effectiveStatus)
                .stream()
                .map(QueueEntryMapper::toDto)
                .toList();
    }

    public QueueEntryDto callNext(Long serviceId) {
        QueueEntryEntity entry = repository
                .findFirstByServiceIdAndStatusOrderByArrivalTimeAsc(serviceId, "WAITING")
                .orElseThrow(() -> new IllegalStateException("No waiting entries for service " + serviceId));

        entry.setStatus("CALLED");
        entry.setCallTime(LocalDateTime.now());

        QueueEntryEntity updated = repository.save(entry);
        return QueueEntryMapper.toDto(updated);
    }
}
