package com.example.demo.config;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Formateur;
import com.example.demo.entity.SessionPedagogique;
import com.example.demo.entity.Groupe;
import com.example.demo.entity.Seance;
import com.example.demo.repository.CoursRepository;
import com.example.demo.repository.EtudiantRepository;
import com.example.demo.repository.FormateurRepository;
import com.example.demo.repository.GroupeRepository;
import com.example.demo.repository.SeanceRepository;
import com.example.demo.repository.SessionPedagogiqueRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initData(EtudiantRepository etudiantRepository,
            FormateurRepository formateurRepository,
            CoursRepository coursRepository,
            SessionPedagogiqueRepository sessionRepository,
            GroupeRepository groupeRepository,
            SeanceRepository seanceRepository) {
        return args -> {
            // Seed Sessions FIRST
            SessionPedagogique activeSession = null;
            if (sessionRepository.count() == 0) {
                SessionPedagogique s1 = new SessionPedagogique();
                s1.setCode("2025-S1");
                s1.setNom("Semestre 1 - 2025/2026");
                s1.setDateDebut(LocalDate.of(2025, 9, 1));
                s1.setDateFin(LocalDate.of(2026, 1, 31));
                s1.setActive(true);
                activeSession = sessionRepository.save(s1);

                SessionPedagogique s2 = new SessionPedagogique();
                s2.setCode("2025-S2");
                s2.setNom("Semestre 2 - 2025/2026");
                s2.setDateDebut(LocalDate.of(2026, 2, 1));
                s2.setDateFin(LocalDate.of(2026, 6, 30));
                s2.setActive(false);
                sessionRepository.save(s2);
            } else {
                activeSession = sessionRepository.findByActiveTrue().orElse(null);
            }

            // Seed Etudiants
            if (etudiantRepository.count() == 0) {
                Etudiant e1 = new Etudiant(null, "M001", "heni", "ben amara", "heni@gmail.com", LocalDate.now(),
                        "etudiant");
                Etudiant e2 = new Etudiant(null, "M002", "ali", "salah", "ali@gmail.com", LocalDate.now(), "etudiant2");
                Etudiant e3 = new Etudiant(null, "M003", "oussama", "salah", "alah@gmail.com", LocalDate.now(),
                        "etudiant3");
                etudiantRepository.save(e1);
                etudiantRepository.save(e2);
                etudiantRepository.save(e3);
            }

            // Seed Formateurs
            if (formateurRepository.count() == 0) {
                Formateur f1 = new Formateur(null, "oussema", "JAVA", "oussema@gmail.com", "formateur");
                formateurRepository.save(f1);
                Formateur f2 = new Formateur(null, "hedi", "Python", "hedi@gmail.com", "formateur2");
                formateurRepository.save(f2);
            }

            // Seed Cours
            if (coursRepository.count() == 0 && activeSession != null) {
                Formateur f1 = formateurRepository.findAll().get(0);
                Formateur f2 = formateurRepository.findAll().get(1);

                Cours c1 = new Cours();
                c1.setCode("C001");
                c1.setTitre("Java");
                c1.setDescription("Introduction to Java");
                c1.setFormateur(f1);
                c1.setSession(activeSession);
                coursRepository.save(c1);

                Cours c2 = new Cours();
                c2.setCode("C002");
                c2.setTitre("Python");
                c2.setDescription("Introduction to Python");
                c2.setFormateur(f2);
                c2.setSession(activeSession);
                coursRepository.save(c2);

                Cours c3 = new Cours();
                c3.setCode("C003");
                c3.setTitre("C++");
                c3.setDescription("Introduction to C++");
                c3.setFormateur(f1);
                c3.setSession(activeSession);
                coursRepository.save(c3);
            }

            // Seed Groupes
            if (groupeRepository.count() == 0) {
                Groupe tp1 = new Groupe();
                tp1.setCode("TP1");
                tp1.setNom("Groupe TP 1");
                tp1.setCapacite(25);
                groupeRepository.save(tp1);

                Groupe tp2 = new Groupe();
                tp2.setCode("TP2");
                tp2.setNom("Groupe TP 2");
                tp2.setCapacite(25);
                groupeRepository.save(tp2);

                // Assign students to groups
                Etudiant e1 = etudiantRepository.findByUsername("etudiant").orElse(null);
                Etudiant e2 = etudiantRepository.findByUsername("etudiant2").orElse(null);
                Etudiant e3 = etudiantRepository.findByUsername("etudiant3").orElse(null);

                if (e1 != null) {
                    tp1.getEtudiants().add(e1);
                }
                if (e2 != null) {
                    tp1.getEtudiants().add(e2);
                }
                if (e3 != null) {
                    tp2.getEtudiants().add(e3);
                }

                groupeRepository.save(tp1);
                groupeRepository.save(tp2);

                // Seed Seances
                if (seanceRepository.count() == 0 && coursRepository.count() > 0) {
                    Cours c1 = coursRepository.findAll().get(0); // Java

                    Seance s1 = new Seance();
                    s1.setCours(c1);
                    s1.setGroupe(tp1);
                    s1.setFormateur(c1.getFormateur());
                    s1.setDate(LocalDate.now().plusDays(1)); // Tomorrow
                    s1.setHeureDebut(LocalTime.of(8, 30));
                    s1.setHeureFin(LocalTime.of(10, 30));
                    s1.setSalle("A101");
                    s1.setTypeSeance("TP");
                    seanceRepository.save(s1);

                    Seance s2 = new Seance();
                    s2.setCours(c1);
                    s2.setGroupe(tp2); // Different group
                    s2.setFormateur(c1.getFormateur());
                    s2.setDate(LocalDate.now().plusDays(1));
                    s2.setHeureDebut(LocalTime.of(10, 30));
                    s2.setHeureFin(LocalTime.of(12, 30));
                    s2.setSalle("A102"); // Different room
                    s2.setTypeSeance("TP");
                    seanceRepository.save(s2);
                }
            }
        };
    }
}
