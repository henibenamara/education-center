package com.example.demo.service;

import com.example.demo.entity.Cours;
import com.example.demo.repository.CoursRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CoursService {

    private final CoursRepository coursRepository;

    public CoursService(CoursRepository coursRepository) {
        this.coursRepository = coursRepository;
    }

    public List<Cours> findAll() {
        return coursRepository.findAll();
    }

    public Optional<Cours> findByCode(String code) {
        return coursRepository.findByCode(code);
    }

    public Cours save(Cours cours) {
        return coursRepository.save(cours);
    }

    public void deleteByCode(String code) {
        coursRepository.deleteById(code);
    }

    public long count() {
        return coursRepository.count();
    }

    /**
     * Get all courses taught by a specific formateur
     */
    public List<Cours> findByFormateurId(Long formateurId) {
        return coursRepository.findAll()
                .stream()
                .filter(cours -> cours.getFormateur() != null && cours.getFormateur().getId().equals(formateurId))
                .toList();
    }
}
