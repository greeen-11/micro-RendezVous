package org.example.queueservice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QueueEntryRepository extends JpaRepository<QueueEntryEntity, Long> {

    List<QueueEntryEntity> findByServiceIdAndStatusOrderByArrivalTimeAsc(Long serviceId, String status);

    Optional<QueueEntryEntity> findFirstByServiceIdAndStatusOrderByArrivalTimeAsc(Long serviceId, String status);

    Optional<QueueEntryEntity> findFirstByBookingIdOrderByArrivalTimeDesc(Long bookingId);
}
