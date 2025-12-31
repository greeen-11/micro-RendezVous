package org.example.queueservice;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "queue_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QueueEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private Long serviceId;

    @Column(nullable = false)
    private String status;  // WAITING, CALLED, COMPLETED, CANCELLED

    @Column(nullable = false)
    private LocalDate date; // date du RDV / du passage

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    private LocalDateTime callTime;

    private LocalDateTime completionTime;
}
