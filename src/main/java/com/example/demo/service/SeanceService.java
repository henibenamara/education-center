package com.example.demo.service;

import com.example.demo.entity.Seance;
import com.example.demo.repository.SeanceRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class SeanceService {

    private final SeanceRepository seanceRepository;

    public SeanceService(SeanceRepository seanceRepository) {
        this.seanceRepository = seanceRepository;
    }

    public List<Seance> findAll() {
        return seanceRepository.findAll();
    }

    public Optional<Seance> findById(Long id) {
        return seanceRepository.findById(id);
    }

    public Seance save(Seance seance) {
        if (checkConflict(seance)) {
            // In a real app, you might throw a custom exception or handle this more
            // gracefully
            throw new RuntimeException("Conflict detected: Room or Formateur is already booked for this time slot.");
        }
        return seanceRepository.save(seance);
    }

    public void deleteById(Long id) {
        seanceRepository.deleteById(id);
    }

    public List<Seance> getSeancesByWeek(LocalDate startOfWeek, LocalDate endOfWeek) {
        return seanceRepository.findByDateBetweenOrderByDateAsc(startOfWeek, endOfWeek);
    }

    /**
     * Check for scheduling conflicts (Formateur or Room double-booking)
     * Returns true if conflict exists
     */
    public boolean checkConflict(Seance newSeance) {
        // Check 1: Formateur conflict
        List<Seance> formateurSeances = seanceRepository.findByFormateurAndDate(
                newSeance.getFormateur(), newSeance.getDate());

        for (Seance existing : formateurSeances) {
            // Skip checking against itself during update
            if (existing.getId().equals(newSeance.getId()))
                continue;

            if (timeOverlap(existing, newSeance)) {
                return true; // Formateur busy
            }
        }

        // Check 2: Room conflict
        List<Seance> salleSeances = seanceRepository.findBySalleAndDate(
                newSeance.getSalle(), newSeance.getDate());

        for (Seance existing : salleSeances) {
            // Skip checking against itself during update
            if (existing.getId().equals(newSeance.getId()))
                continue;

            if (timeOverlap(existing, newSeance)) {
                return true; // Room occupied
            }
        }

        return false;
    }

    private boolean timeOverlap(Seance s1, Seance s2) {
        // Overlap if (Start1 < End2) and (Start2 < End1)
        return s1.getHeureDebut().isBefore(s2.getHeureFin()) &&
                s2.getHeureDebut().isBefore(s1.getHeureFin());
    }
}
