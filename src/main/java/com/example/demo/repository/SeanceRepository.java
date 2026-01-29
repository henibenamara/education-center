package com.example.demo.repository;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Formateur;
import com.example.demo.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {
    List<Seance> findByCoursOrderByDateAsc(Cours cours);

    List<Seance> findByFormateurAndDate(Formateur formateur, LocalDate date);

    List<Seance> findByFormateurOrderByDateAsc(Formateur formateur);

    List<Seance> findByDateBetweenOrderByDateAsc(LocalDate start, LocalDate end);

    List<Seance> findBySalleAndDate(String salle, LocalDate date);
}
