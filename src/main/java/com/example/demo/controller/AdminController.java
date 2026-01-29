package com.example.demo.controller;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Formateur;
import com.example.demo.entity.Inscription;
import com.example.demo.entity.Note;
import com.example.demo.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final EtudiantService etudiantService;
    private final CoursService coursService;
    private final FormateurService formateurService;
    private final InscriptionService inscriptionService;
    private final NoteService noteService;
    private final SessionService sessionService;

    public AdminController(EtudiantService etudiantService, CoursService coursService,
            FormateurService formateurService,
            InscriptionService inscriptionService,
            NoteService noteService,
            SessionService sessionService) {
        this.etudiantService = etudiantService;
        this.formateurService = formateurService;
        this.coursService = coursService;
        this.inscriptionService = inscriptionService;
        this.noteService = noteService;
        this.sessionService = sessionService;
    }

    @GetMapping
    public String home(Model model) {
        model.addAttribute("countEtudiants", etudiantService.count());
        model.addAttribute("countFormateurs", formateurService.count());
        model.addAttribute("countCours", coursService.count());
        model.addAttribute("countInscriptions", inscriptionService.count());
        model.addAttribute("countNotes", noteService.count());
        return "admin/home";
    }

    // --- Etudiant Management ---

    @GetMapping("/etudiants")
    public String listEtudiants(Model model) {
        java.util.List<Etudiant> etudiants = etudiantService.findAll();
        java.util.Map<Long, Double> averages = new java.util.HashMap<>();
        for (Etudiant e : etudiants) {
            averages.put(e.getId(), noteService.calculateAverage(e.getId()));
        }
        model.addAttribute("etudiants", etudiants);
        model.addAttribute("averages", averages);
        return "admin/etudiants";
    }

    @GetMapping("/etudiants/new")
    public String showCreateStudentForm(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        return "admin/etudiant_form";
    }

    @PostMapping("/etudiants")
    public String saveStudent(@ModelAttribute Etudiant etudiant) {
        if (etudiant.getDateInscription() == null) {
            etudiant.setDateInscription(java.time.LocalDate.now());
        }
        etudiantService.save(etudiant);
        return "redirect:/admin/etudiants";
    }

    @GetMapping("/etudiants/edit/{id}")
    public String showEditStudentForm(@PathVariable Long id, Model model) {
        model.addAttribute("etudiant", etudiantService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid student Id:" + id)));
        return "admin/etudiant_form";
    }

    @GetMapping("/etudiants/delete/{id}")
    public String deleteStudent(@PathVariable Long id) {
        etudiantService.deleteById(id);
        return "redirect:/admin/etudiants";
    }

    // --- Formateur Management ---

    @GetMapping("/formateurs")
    public String listFormateurs(Model model) {
        model.addAttribute("formateurs", formateurService.findAll());
        return "admin/formateurs";
    }

    @GetMapping("/formateurs/new")
    public String showCreateFormateurForm(Model model) {
        model.addAttribute("formateur", new com.example.demo.entity.Formateur());
        return "admin/formateur_form";
    }

    @PostMapping("/formateurs")
    public String saveFormateur(@ModelAttribute com.example.demo.entity.Formateur formateur) {
        formateurService.save(formateur);
        return "redirect:/admin/formateurs";
    }

    @GetMapping("/formateurs/edit/{id}")
    public String showEditFormateurForm(@PathVariable Long id, Model model) {
        model.addAttribute("formateur", formateurService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid formateur Id:" + id)));
        return "admin/formateur_form";
    }

    @GetMapping("/formateurs/delete/{id}")
    public String deleteFormateur(@PathVariable Long id) {
        formateurService.deleteById(id);
        return "redirect:/admin/formateurs";
    }

    // --- Cours Management ---

    @GetMapping("/cours")
    public String listCours(Model model) {
        model.addAttribute("coursList", coursService.findAll());
        return "admin/cours";
    }

    @GetMapping("/cours/new")
    public String showCreateCourseForm(Model model) {
        model.addAttribute("cours", new Cours());
        model.addAttribute("formateurs", formateurService.findAll());
        model.addAttribute("sessions", sessionService.findAll());
        return "admin/cours_form";
    }

    @PostMapping("/cours")
    public String saveCourse(@ModelAttribute Cours cours) {
        coursService.save(cours);
        return "redirect:/admin/cours";
    }

    @GetMapping("/cours/edit/{code}")
    public String showEditCourseForm(@PathVariable String code, Model model) {
        model.addAttribute("cours", coursService.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Course not found")));
        model.addAttribute("formateurs", formateurService.findAll());
        model.addAttribute("sessions", sessionService.findAll());
        return "admin/cours_form";
    }

    @GetMapping("/cours/delete/{code}")
    public String deleteCourse(@PathVariable String code) {
        coursService.deleteByCode(code);
        return "redirect:/admin/cours";
    }

    // --- Inscription Management ---

    @GetMapping("/inscriptions")
    public String listInscriptions(Model model) {
        model.addAttribute("inscriptions", inscriptionService.findAll());
        return "admin/inscriptions";
    }

    @GetMapping("/inscriptions/new")
    public String showEnrollmentForm(Model model) {
        model.addAttribute("inscription", new Inscription());
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("coursList", coursService.findAll());
        return "admin/inscription_form";
    }

    @PostMapping("/inscriptions")
    public String enrollStudent(@ModelAttribute Inscription inscription, Model model) {
        try {
            inscription.setDate(java.time.LocalDate.now());
            inscriptionService.inscrire(inscription);
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("etudiants", etudiantService.findAll());
            model.addAttribute("coursList", coursService.findAll());
            return "admin/inscription_form";
        }
        return "redirect:/admin/inscriptions";
    }

    @GetMapping("/inscriptions/delete/{id}")
    public String deleteInscription(@PathVariable Long id) {
        inscriptionService.deleteById(id);
        return "redirect:/admin/inscriptions";
    }

    // --- Note Management ---

    @GetMapping("/notes")
    public String listNotes(Model model) {
        model.addAttribute("notes", noteService.findAll());
        return "admin/notes";
    }

    @GetMapping("/notes/new")
    public String showAddGradeForm(Model model) {
        model.addAttribute("note", new Note());
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("coursList", coursService.findAll());
        return "admin/note_form";
    }

    @PostMapping("/notes")
    public String saveGrade(@ModelAttribute Note note) {
        noteService.save(note);
        return "redirect:/admin/notes";
    }

    @GetMapping("/notes/delete/{id}")
    public String deleteNote(@PathVariable Long id) {
        noteService.deleteById(id);
        return "redirect:/admin/notes";
    }
}
