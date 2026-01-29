package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionPedagogique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code; // e.g., "2025-S1", "2026-S1"

    @Column(nullable = false)
    private String nom; // e.g., "Semestre 1 - 2025/2026"

    private LocalDate dateDebut;
    private LocalDate dateFin;

    private Boolean active = false; // Only one session should be active

    @OneToMany(mappedBy = "session")
    private List<Cours> cours;
}
