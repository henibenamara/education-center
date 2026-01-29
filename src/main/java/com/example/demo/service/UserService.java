package com.example.demo.service;

import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Formateur;
import com.example.demo.repository.EtudiantRepository;
import com.example.demo.repository.FormateurRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final EtudiantRepository etudiantRepository;
    private final FormateurRepository formateurRepository;

    public UserService(EtudiantRepository etudiantRepository, FormateurRepository formateurRepository) {
        this.etudiantRepository = etudiantRepository;
        this.formateurRepository = formateurRepository;
    }

    /**
     * Get the current authenticated username
     */
    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }

    /**
     * Get the current authenticated student
     */
    public Optional<Etudiant> getCurrentEtudiant() {
        String username = getCurrentUsername();
        if (username != null) {
            return etudiantRepository.findByUsername(username);
        }
        return Optional.empty();
    }

    /**
     * Get the current authenticated formateur
     */
    public Optional<Formateur> getCurrentFormateur() {
        String username = getCurrentUsername();
        if (username != null) {
            return formateurRepository.findByUsername(username);
        }
        return Optional.empty();
    }

    /**
     * Get the ID of the current authenticated student
     */
    public Long getCurrentEtudiantId() {
        return getCurrentEtudiant().map(Etudiant::getId).orElse(null);
    }

    /**
     * Get the ID of the current authenticated formateur
     */
    public Long getCurrentFormateurId() {
        return getCurrentFormateur().map(Formateur::getId).orElse(null);
    }
}
