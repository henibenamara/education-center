package com.example.demo.controller;

import com.example.demo.entity.Note;
import com.example.demo.service.NoteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
public class NoteRestController {

    private final NoteService noteService;

    public NoteRestController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping
    public List<Note> getAllNotes() {
        return noteService.findAll();
    }

    @GetMapping("/etudiant/{etudiantId}")
    public List<Note> getNotesByEtudiantId(@PathVariable Long etudiantId) {
        return noteService.findAll().stream()
                .filter(note -> note.getEtudiant().getId().equals(etudiantId))
                .toList();
    }

    @GetMapping("/etudiant/{etudiantId}/average")
    public ResponseEntity<Double> getStudentAverage(@PathVariable Long etudiantId) {
        double average = noteService.calculateAverage(etudiantId);
        return ResponseEntity.ok(average);
    }

    @PostMapping
    public Note createNote(@RequestBody Note note) {
        return noteService.save(note);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
