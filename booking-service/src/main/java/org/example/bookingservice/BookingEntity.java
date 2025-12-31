package org.example.bookingservice;


import jakarta.persistence.*;
        import lombok.*;

        import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ID du service côté service-directory-service
    @Column(nullable = false)
    private Long serviceId;

    // pour l’instant on reste simple : juste un identifiant texte

    private Long userId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private String status; // BOOKED, CANCELLED, COMPLETED, NO_SHOW
}