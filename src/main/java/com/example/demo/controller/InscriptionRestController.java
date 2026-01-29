package com.example.demo.controller;

import com.example.demo.entity.Inscription;
import com.example.demo.service.InscriptionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionRestController {

    private final InscriptionService inscriptionService;

    public InscriptionRestController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @GetMapping
    public List<Inscription> getAllInscriptions(@RequestParam(required = false) Long etudiantId) {
        if (etudiantId != null) {
            return inscriptionService.findByEtudiantId(etudiantId);
        }
        return inscriptionService.findAll();
    }

    @PostMapping
    public Inscription inscrire(@RequestBody Inscription inscription) {
        // Enforce date if missing
        if (inscription.getDate() == null) {
            inscription.setDate(java.time.LocalDate.now());
        }
        return inscriptionService.inscrire(inscription);
    }
}
