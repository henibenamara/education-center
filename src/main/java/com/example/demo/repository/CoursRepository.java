package com.example.demo.repository;

import com.example.demo.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CoursRepository extends JpaRepository<Cours, String> {
    Optional<Cours> findByCode(String code);
}
