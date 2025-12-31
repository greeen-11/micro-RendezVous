package org.example.servicedirectoryservice;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;          // ex : "Consultation générale"

    @Column(nullable = false)
    private String category;      // ex : "HEALTH", "ADMIN"

    @Column(nullable = false)
    private Integer slotDurationMinutes;  // durée standard du RDV

    @Column(nullable = false)
    private Integer capacity;     // nb max de personnes en parallèle
}
