package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cours {

    @Id
    @Column(unique = true, nullable = false)
    private String code;

    private String titre;
    private String description;

    @ManyToOne
    private Formateur formateur;

    @ManyToOne
    @JoinColumn(name = "session_id")
    private SessionPedagogique session;
}
