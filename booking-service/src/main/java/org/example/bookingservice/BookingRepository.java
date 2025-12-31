package org.example.bookingservice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    List<BookingEntity> findAll();

    List<BookingEntity> findByUserId(Long userId);

    List<BookingEntity> findByServiceIdAndDate(Long serviceId, LocalDate date);

    void deleteById(Long id);
}
