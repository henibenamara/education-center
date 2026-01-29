package com.example.demo.repository;

import com.example.demo.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {
    boolean existsByEtudiantIdAndCoursCode(Long etudiantId, String coursCode);

    java.util.List<Inscription> findByEtudiantId(Long etudiantId);
}
