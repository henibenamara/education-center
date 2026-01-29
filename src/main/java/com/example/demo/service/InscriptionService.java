package com.example.demo.service;

import com.example.demo.entity.Inscription;
import com.example.demo.repository.InscriptionRepository;
import org.springframework.stereotype.Service;

@Service
public class InscriptionService {

    private final InscriptionRepository inscriptionRepository;

    public InscriptionService(InscriptionRepository inscriptionRepository) {
        this.inscriptionRepository = inscriptionRepository;
    }

    public Inscription inscrire(Inscription inscription) {
        if (inscriptionRepository.existsByEtudiantIdAndCoursCode(
                inscription.getEtudiant().getId(),
                inscription.getCours().getCode())) {
            throw new RuntimeException("Etudiant déjà inscrit à ce cours.");
        }
        return inscriptionRepository.save(inscription);
    }

    public java.util.List<Inscription> findAll() {
        return inscriptionRepository.findAll();
    }

    public java.util.List<Inscription> findByEtudiantId(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId);
    }

    public void deleteById(Long id) {
        inscriptionRepository.deleteById(id);
    }

    public long count() {
        return inscriptionRepository.count();
    }

    /**
     * Get all courses a student is enrolled in
     */
    public java.util.List<com.example.demo.entity.Cours> findCoursForEtudiant(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId)
                .stream()
                .map(Inscription::getCours)
                .toList();
    }
}
