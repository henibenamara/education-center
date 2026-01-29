package com.example.demo.controller;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Inscription;
import com.example.demo.entity.Note;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    private final UserService userService;
    private final InscriptionService inscriptionService;
    private final CoursService coursService;
    private final NoteService noteService;
    private final EtudiantService etudiantService;
    private final MockMailService mockMailService;
    private final SeanceService seanceService;

    public EtudiantController(UserService userService, InscriptionService inscriptionService,
            CoursService coursService, NoteService noteService,
            EtudiantService etudiantService, MockMailService mockMailService,
            SeanceService seanceService) {
        this.userService = userService;
        this.inscriptionService = inscriptionService;
        this.coursService = coursService;
        this.noteService = noteService;
        this.etudiantService = etudiantService;
        this.mockMailService = mockMailService;
        this.seanceService = seanceService;
    }

    /**
     * Student Dashboard
     */
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Etudiant etudiant = userService.getCurrentEtudiant()
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        Long etudiantId = etudiant.getId();

        // Get enrolled courses
        List<Cours> mesCours = inscriptionService.findCoursForEtudiant(etudiantId);

        // Calculate average
        double moyenne = noteService.calculateAverage(etudiantId);

        // Get grade count
        long nombreNotes = noteService.findAll().stream()
                .filter(note -> note.getEtudiant().getId().equals(etudiantId))
                .count();

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("nombreCours", mesCours.size());
        model.addAttribute("moyenne", String.format("%.2f", moyenne));
        model.addAttribute("nombreNotes", nombreNotes);
        model.addAttribute("mesCours", mesCours);

        return "etudiant/dashboard";
    }

    /**
     * My Courses - List of enrolled courses
     */
    @GetMapping("/cours")
    public String mesCours(Model model) {
        Long etudiantId = userService.getCurrentEtudiantId();
        List<Cours> mesCours = inscriptionService.findCoursForEtudiant(etudiantId);

        model.addAttribute("coursList", mesCours);
        return "etudiant/mes_cours";
    }

    /**
     * My Grades - Grade report
     */
    @GetMapping("/notes")
    public String mesNotes(Model model) {
        Etudiant etudiant = userService.getCurrentEtudiant()
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        Long etudiantId = etudiant.getId();

        // Get all grades for the student
        List<Note> notes = noteService.findAll().stream()
                .filter(note -> note.getEtudiant().getId().equals(etudiantId))
                .toList();

        // Calculate average
        double moyenne = noteService.calculateAverage(etudiantId);

        // Get grades by course
        Map<String, Double> gradesByCourse = noteService.getGradesByCourse(etudiantId);

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("notes", notes);
        model.addAttribute("moyenne", String.format("%.2f", moyenne));
        model.addAttribute("gradesByCourse", gradesByCourse);

        return "etudiant/mes_notes";
    }

    /**
     * Available Courses - Browse courses not yet enrolled in
     */
    @GetMapping("/cours/available")
    public String coursDisponibles(Model model) {
        Long etudiantId = userService.getCurrentEtudiantId();

        // Get all courses
        List<Cours> allCours = coursService.findAll();

        // Get enrolled courses
        List<Cours> enrolledCours = inscriptionService.findCoursForEtudiant(etudiantId);

        // Filter to get only non-enrolled courses
        List<Cours> availableCours = allCours.stream()
                .filter(cours -> !enrolledCours.contains(cours))
                .toList();

        model.addAttribute("coursList", availableCours);
        return "etudiant/cours_disponibles";
    }

    /**
     * Enroll in a course
     */
    @PostMapping("/cours/enroll/{code}")
    public String enrollInCourse(@PathVariable String code) {
        Etudiant etudiant = userService.getCurrentEtudiant()
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        Cours cours = coursService.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Cours not found"));

        // Create inscription
        Inscription inscription = new Inscription();
        inscription.setEtudiant(etudiant);
        inscription.setCours(cours);
        inscription.setDate(LocalDate.now());

        try {
            inscriptionService.inscrire(inscription);

            // Send email notifications
            mockMailService.sendEnrollmentConfirmation(etudiant, cours);
            mockMailService.notifyFormateurOfEnrollment(cours.getFormateur(), etudiant, cours);

        } catch (RuntimeException e) {
            // Already enrolled - redirect with error
            return "redirect:/etudiant/cours/available?error=" + e.getMessage();
        }

        return "redirect:/etudiant/cours";
    }

    /**
     * View student's schedule (Emploi du temps)
     */
    @GetMapping("/emploi-du-temps")
    public String emploiDuTemps(Model model) {
        Etudiant etudiant = userService.getCurrentEtudiant()
                .orElseThrow(() -> new RuntimeException("Etudiant not found"));

        // Get all courses the student is enrolled in
        List<Cours> mesCours = inscriptionService.findCoursForEtudiant(etudiant.getId());

        // Get all seances for these courses
        List<com.example.demo.entity.Seance> seances = seanceService.findAll().stream()
                .filter(seance -> mesCours.contains(seance.getCours()))
                .filter(seance -> seance.getGroupe() == null ||
                        seance.getGroupe().getEtudiants().contains(etudiant))
                .sorted((s1, s2) -> s1.getDate().compareTo(s2.getDate()))
                .toList();

        model.addAttribute("seances", seances);
        model.addAttribute("etudiant", etudiant);
        return "etudiant/emploi_du_temps";
    }
}
