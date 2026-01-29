package com.example.demo.controller;

import com.example.demo.entity.Formateur;
import com.example.demo.service.FormateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formateurs")
public class FormateurRestController {

    private final FormateurService formateurService;

    public FormateurRestController(FormateurService formateurService) {
        this.formateurService = formateurService;
    }

    @GetMapping
    public List<Formateur> getAllFormateurs() {
        return formateurService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Formateur> getFormateurById(@PathVariable Long id) {
        return formateurService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Formateur createFormateur(@RequestBody Formateur formateur) {
        return formateurService.save(formateur);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Formateur> updateFormateur(@PathVariable Long id, @RequestBody Formateur formateur) {
        return formateurService.findById(id)
                .map(existingFormateur -> {
                    formateur.setId(id);
                    return ResponseEntity.ok(formateurService.save(formateur));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFormateur(@PathVariable Long id) {
        if (formateurService.findById(id).isPresent()) {
            formateurService.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
