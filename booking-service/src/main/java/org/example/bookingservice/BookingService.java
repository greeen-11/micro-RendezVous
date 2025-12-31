package org.example.bookingservice;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository repository;
    private final RestTemplate restTemplate;

    @Value("${service-directory.base-url}")
    private String serviceDirectoryBaseUrl;

    public BookingDto createBooking(BookingDto dto) {
        // 1) Vérifier que le service existe dans service-directory-service
        String url = serviceDirectoryBaseUrl + "/services/" + dto.getServiceId();

        ResponseEntity<ServiceInfoDto> response =
                restTemplate.getForEntity(url, ServiceInfoDto.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalArgumentException("Service not found with id " + dto.getServiceId());
        }

        // TODO : plus tard, vérifier les conflits de créneau avec response.getBody().getCapacity()

        BookingEntity entity = BookingMapper.toEntity(dto);
        entity.setStatus("BOOKED");
        BookingEntity saved = repository.save(entity);
        return BookingMapper.toDto(saved);
    }

    public BookingDto getBooking(Long id) {
        return repository.findById(id)
                .map(BookingMapper::toDto)
                .orElse(null);
    }

    public List<BookingDto> getBookingsByUser(Long userId) {
        return repository.findByUserId(userId)
                .stream()
                .map(BookingMapper::toDto)
                .toList();
    }

    public List<BookingDto> getBookingsByServiceAndDate(Long serviceId, LocalDate date) {
        return repository.findByServiceIdAndDate(serviceId, date)
                .stream()
                .map(BookingMapper::toDto)
                .toList();
    }

    public List<BookingDto> getAllBookings() {
        return repository.findAll()
                .stream()
                .map(BookingMapper::toDto)
                .toList();
    }

    public void deleteBooking(Long id) {
        repository.deleteById(id);
    }
}
