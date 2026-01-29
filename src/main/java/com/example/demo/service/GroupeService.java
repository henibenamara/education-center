package com.example.demo.service;

import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Groupe;
import com.example.demo.repository.EtudiantRepository;
import com.example.demo.repository.GroupeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class GroupeService {

    private final GroupeRepository groupeRepository;
    private final EtudiantRepository etudiantRepository;

    public GroupeService(GroupeRepository groupeRepository, EtudiantRepository etudiantRepository) {
        this.groupeRepository = groupeRepository;
        this.etudiantRepository = etudiantRepository;
    }

    public List<Groupe> findAll() {
        return groupeRepository.findAllByOrderByCodeAsc();
    }

    public Optional<Groupe> findById(Long id) {
        return groupeRepository.findById(id);
    }

    public Optional<Groupe> findByCode(String code) {
        return groupeRepository.findByCode(code);
    }

    public Groupe save(Groupe groupe) {
        return groupeRepository.save(groupe);
    }

    public void deleteById(Long id) {
        groupeRepository.deleteById(id);
    }

    /**
     * Add a student to a group
     */
    @Transactional
    public void addEtudiantToGroupe(Long groupeId, Long etudiantId) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe not found"));
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        if (!groupe.getEtudiants().contains(etudiant)) {
            groupe.getEtudiants().add(etudiant);
            groupeRepository.save(groupe);
        }
    }

    /**
     * Remove a student from a group
     */
    @Transactional
    public void removeEtudiantFromGroupe(Long groupeId, Long etudiantId) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe not found"));
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        groupe.getEtudiants().remove(etudiant);
        groupeRepository.save(groupe);
    }

    /**
     * Get all students in a group
     */
    public List<Etudiant> getEtudiantsByGroupe(Long groupeId) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe not found"));
        return groupe.getEtudiants();
    }

    public long count() {
        return groupeRepository.count();
    }
}
