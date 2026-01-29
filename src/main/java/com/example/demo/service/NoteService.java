package com.example.demo.service;

import com.example.demo.entity.Note;
import com.example.demo.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Note save(Note note) {
        return noteRepository.save(note);
    }

    public double calculateAverage(Long etudiantId) {
        List<Note> notes = noteRepository.findByEtudiantId(etudiantId);
        if (notes.isEmpty()) {
            return 0.0;
        }
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    public List<Note> findAll() {
        return noteRepository.findAll();
    }

    public void deleteById(Long id) {
        noteRepository.deleteById(id);
    }

    public long count() {
        return noteRepository.count();
    }

    /**
     * Get grades by course code
     */
    public List<Note> findByCourseCode(String courseCode) {
        return noteRepository.findAll()
                .stream()
                .filter(note -> note.getCours() != null && note.getCours().getCode().equals(courseCode))
                .toList();
    }

    /**
     * Calculate average grade for a course
     */
    public double calculateCourseAverage(String courseCode) {
        List<Note> notes = findByCourseCode(courseCode);
        if (notes.isEmpty()) {
            return 0.0;
        }
        return notes.stream()
                .mapToDouble(Note::getValeur)
                .average()
                .orElse(0.0);
    }

    /**
     * Calculate success rate for a course (students with grade >= 10)
     */
    public double calculateSuccessRate(String courseCode) {
        List<Note> notes = findByCourseCode(courseCode);
        if (notes.isEmpty()) {
            return 0.0;
        }
        long passingGrades = notes.stream()
                .filter(note -> note.getValeur() >= 10.0)
                .count();
        return (passingGrades * 100.0) / notes.size();
    }

    /**
     * Get grades grouped by course for a student
     */
    public java.util.Map<String, Double> getGradesByCourse(Long etudiantId) {
        List<Note> notes = noteRepository.findByEtudiantId(etudiantId);
        return notes.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        note -> note.getCours().getTitre(),
                        java.util.stream.Collectors.averagingDouble(Note::getValeur)));
    }
}
