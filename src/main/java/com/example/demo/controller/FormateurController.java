package com.example.demo.controller;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Formateur;
import com.example.demo.entity.Note;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/formateur")
public class FormateurController {

        private final UserService userService;
        private final CoursService coursService;
        private final NoteService noteService;
        private final InscriptionService inscriptionService;
        private final EtudiantService etudiantService;
        private final SeanceService seanceService;

        public FormateurController(UserService userService, CoursService coursService,
                        NoteService noteService, InscriptionService inscriptionService,
                        EtudiantService etudiantService, SeanceService seanceService) {
                this.userService = userService;
                this.coursService = coursService;
                this.noteService = noteService;
                this.inscriptionService = inscriptionService;
                this.etudiantService = etudiantService;
                this.seanceService = seanceService;
        }

        /**
         * Formateur Dashboard
         */
        @GetMapping("/dashboard")
        public String dashboard(Model model) {
                Formateur formateur = userService.getCurrentFormateur()
                                .orElseThrow(() -> new RuntimeException("Formateur not found"));

                Long formateurId = formateur.getId();

                // Get courses taught by this formateur
                List<Cours> mesCours = coursService.findByFormateurId(formateurId);

                // Count total students across all courses
                long totalEtudiants = mesCours.stream()
                                .mapToLong(cours -> inscriptionService.findAll().stream()
                                                .filter(inscription -> inscription.getCours().getCode()
                                                                .equals(cours.getCode()))
                                                .count())
                                .sum();

                model.addAttribute("formateur", formateur);
                model.addAttribute("nombreCours", mesCours.size());
                model.addAttribute("totalEtudiants", totalEtudiants);
                model.addAttribute("mesCours", mesCours);

                return "formateur/dashboard";
        }

        /**
         * My Courses - List of courses taught
         */
        @GetMapping("/cours")
        public String mesCours(Model model) {
                Long formateurId = userService.getCurrentFormateurId();
                List<Cours> mesCours = coursService.findByFormateurId(formateurId);

                model.addAttribute("coursList", mesCours);
                return "formateur/mes_cours";
        }

        /**
         * Course Students - View students enrolled in a course
         */
        @GetMapping("/cours/{code}/students")
        public String etudiantsCours(@PathVariable String code, Model model) {
                Cours cours = coursService.findByCode(code)
                                .orElseThrow(() -> new RuntimeException("Cours not found"));

                // Verify this formateur teaches this course
                Long formateurId = userService.getCurrentFormateurId();
                if (!cours.getFormateur().getId().equals(formateurId)) {
                        return "redirect:/formateur/cours";
                }

                // Get students enrolled in this course
                List<Etudiant> etudiants = inscriptionService.findAll().stream()
                                .filter(inscription -> inscription.getCours().getCode().equals(code))
                                .map(inscription -> inscription.getEtudiant())
                                .toList();

                // Get grades for each student in this course
                Map<Long, Double> grades = new HashMap<>();
                for (Etudiant etudiant : etudiants) {
                        List<Note> notes = noteService.findAll().stream()
                                        .filter(note -> note.getEtudiant().getId().equals(etudiant.getId())
                                                        && note.getCours().getCode().equals(code))
                                        .toList();
                        if (!notes.isEmpty()) {
                                grades.put(etudiant.getId(), notes.get(0).getValeur());
                        }
                }

                model.addAttribute("cours", cours);
                model.addAttribute("etudiants", etudiants);
                model.addAttribute("grades", grades);

                return "formateur/etudiants_cours";
        }

        /**
         * Grade Management - View and manage grades for a course
         */
        @GetMapping("/cours/{code}/notes")
        public String gestionNotes(@PathVariable String code, Model model) {
                Cours cours = coursService.findByCode(code)
                                .orElseThrow(() -> new RuntimeException("Cours not found"));

                // Verify this formateur teaches this course
                Long formateurId = userService.getCurrentFormateurId();
                if (!cours.getFormateur().getId().equals(formateurId)) {
                        return "redirect:/formateur/cours";
                }

                // Get all notes for this course
                List<Note> notes = noteService.findByCourseCode(code);

                // Get students enrolled in this course
                List<Etudiant> etudiants = inscriptionService.findAll().stream()
                                .filter(inscription -> inscription.getCours().getCode().equals(code))
                                .map(inscription -> inscription.getEtudiant())
                                .toList();

                model.addAttribute("cours", cours);
                model.addAttribute("notes", notes);
                model.addAttribute("etudiants", etudiants);
                model.addAttribute("newNote", new Note());

                return "formateur/gestion_notes";
        }

        /**
         * Add Grade
         */
        @PostMapping("/notes")
        public String ajouterNote(@RequestParam Long etudiantId,
                        @RequestParam String coursCode,
                        @RequestParam Double valeur) {
                // Get the student and course
                Etudiant etudiant = etudiantService.findById(etudiantId)
                                .orElseThrow(() -> new RuntimeException("Student not found"));

                Cours cours = coursService.findByCode(coursCode)
                                .orElseThrow(() -> new RuntimeException("Course not found"));

                // Create and save the note
                Note note = new Note();
                note.setEtudiant(etudiant);
                note.setCours(cours);
                note.setValeur(valeur);

                noteService.save(note);

                return "redirect:/formateur/cours/" + coursCode + "/notes";
        }

        /**
         * Course Statistics
         */
        @GetMapping("/cours/{code}/statistiques")
        public String statistiquesCours(@PathVariable String code, Model model) {
                Cours cours = coursService.findByCode(code)
                                .orElseThrow(() -> new RuntimeException("Cours not found"));

                // Verify this formateur teaches this course
                Long formateurId = userService.getCurrentFormateurId();
                if (!cours.getFormateur().getId().equals(formateurId)) {
                        return "redirect:/formateur/cours";
                }

                // Calculate statistics
                double moyenne = noteService.calculateCourseAverage(code);
                double tauxReussite = noteService.calculateSuccessRate(code);
                long nombreEtudiants = inscriptionService.findAll().stream()
                                .filter(inscription -> inscription.getCours().getCode().equals(code))
                                .count();
                long nombreNotes = noteService.findByCourseCode(code).size();

                model.addAttribute("cours", cours);
                model.addAttribute("moyenne", String.format("%.2f", moyenne));
                model.addAttribute("tauxReussite", String.format("%.1f", tauxReussite));
                model.addAttribute("nombreEtudiants", nombreEtudiants);
                model.addAttribute("nombreNotes", nombreNotes);

                return "formateur/statistiques";
        }

        /**
         * View formateur's schedule (Emploi du temps)
         */
        @GetMapping("/emploi-du-temps")
        public String emploiDuTemps(Model model) {
                Formateur formateur = userService.getCurrentFormateur()
                                .orElseThrow(() -> new RuntimeException("Formateur not found"));

                // Get all seances for this formateur
                List<com.example.demo.entity.Seance> seances = seanceService.findAll().stream()
                                .filter(seance -> seance.getFormateur().getId().equals(formateur.getId()))
                                .sorted((s1, s2) -> s1.getDate().compareTo(s2.getDate()))
                                .toList();

                model.addAttribute("seances", seances);
                model.addAttribute("formateur", formateur);
                return "formateur/emploi_du_temps";
        }
}
