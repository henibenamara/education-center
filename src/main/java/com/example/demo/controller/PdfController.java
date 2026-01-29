package com.example.demo.controller;

import com.example.demo.service.PdfService;
import com.example.demo.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private final PdfService pdfService;
    private final UserService userService;

    public PdfController(PdfService pdfService, UserService userService) {
        this.pdfService = pdfService;
        this.userService = userService;
    }

    /**
     * Student downloads their grade report
     */
    @GetMapping("/etudiant/rapport/notes")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<byte[]> downloadStudentGradeReport() {
        Long etudiantId = userService.getCurrentEtudiantId();

        byte[] pdfBytes = pdfService.generateStudentGradeReport(etudiantId);

        String filename = "releve_notes_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    /**
     * Formateur downloads course report
     */
    @GetMapping("/formateur/cours/{code}/rapport")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<byte[]> downloadCourseReport(@PathVariable String code) {
        byte[] pdfBytes = pdfService.generateCourseReport(code);

        String filename = "rapport_cours_" + code + "_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    /**
     * Admin downloads student list
     */
    @GetMapping("/admin/rapport/etudiants")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadStudentList() {
        byte[] pdfBytes = pdfService.generateStudentListReport();

        String filename = "liste_etudiants_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
