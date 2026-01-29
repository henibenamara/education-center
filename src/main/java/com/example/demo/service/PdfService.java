package com.example.demo.service;

import com.example.demo.entity.Cours;
import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Note;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    private final NoteService noteService;
    private final EtudiantService etudiantService;
    private final CoursService coursService;
    private final InscriptionService inscriptionService;

    public PdfService(NoteService noteService, EtudiantService etudiantService,
            CoursService coursService, InscriptionService inscriptionService) {
        this.noteService = noteService;
        this.etudiantService = etudiantService;
        this.coursService = coursService;
        this.inscriptionService = inscriptionService;
    }

    /**
     * Generate grade report PDF for a student
     */
    public byte[] generateStudentGradeReport(Long etudiantId) {
        try {
            Etudiant etudiant = etudiantService.findById(etudiantId)
                    .orElseThrow(() -> new RuntimeException("Student not found"));

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
            Document document = new Document(pdfDoc);

            // Header
            document.add(new Paragraph("RELEVÉ DE NOTES")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Centre de Formation - Institut International Technologie")
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("\n"));

            // Student info
            document.add(new Paragraph("Étudiant: " + etudiant.getPrenom() + " " + etudiant.getNom())
                    .setFontSize(12)
                    .setBold());
            document.add(new Paragraph("Matricule: " + etudiant.getMatricule()));
            document.add(new Paragraph("Email: " + etudiant.getEmail()));
            document.add(new Paragraph("\n"));

            // Grades table
            List<Note> notes = noteService.findAll().stream()
                    .filter(note -> note.getEtudiant().getId().equals(etudiantId))
                    .toList();

            if (notes.isEmpty()) {
                document.add(new Paragraph("Aucune note enregistrée.").setItalic());
            } else {
                Table table = new Table(UnitValue.createPercentArray(new float[] { 3, 2, 1 }));
                table.setWidth(UnitValue.createPercentValue(100));

                // Table headers
                table.addHeaderCell(new Cell().add(new Paragraph("Cours").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Note").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Statut").setBold()));

                // Table rows
                for (Note note : notes) {
                    table.addCell(note.getCours().getTitre());
                    table.addCell(String.format("%.2f / 20", note.getValeur()));
                    table.addCell(note.getValeur() >= 10 ? "Réussi" : "Échoué");
                }

                document.add(table);

                // Average
                double moyenne = noteService.calculateAverage(etudiantId);
                document.add(new Paragraph("\n"));
                document.add(new Paragraph("Moyenne Générale: " + String.format("%.2f / 20", moyenne))
                        .setFontSize(14)
                        .setBold());
            }

            // Footer
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Document généré le: " +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .setFontSize(10)
                    .setItalic()
                    .setTextAlignment(TextAlignment.RIGHT));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage(), e);
        }
    }

    /**
     * Generate course report PDF with all student grades
     */
    public byte[] generateCourseReport(String courseCode) {
        try {
            Cours cours = coursService.findByCode(courseCode)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
            Document document = new Document(pdfDoc);

            // Header
            document.add(new Paragraph("RAPPORT DE COURS")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("\n"));

            // Course info
            document.add(new Paragraph("Cours: " + cours.getTitre()).setFontSize(14).setBold());
            document.add(new Paragraph("Code: " + cours.getCode()));
            document.add(new Paragraph("Formateur: " + cours.getFormateur().getNom()));
            document.add(new Paragraph("\n"));

            // Statistics
            double moyenne = noteService.calculateCourseAverage(courseCode);
            double tauxReussite = noteService.calculateSuccessRate(courseCode);
            long nombreNotes = noteService.findByCourseCode(courseCode).size();

            document.add(new Paragraph("Statistiques:").setBold());
            document.add(new Paragraph("  - Moyenne du cours: " + String.format("%.2f / 20", moyenne)));
            document.add(new Paragraph("  - Taux de réussite: " + String.format("%.1f%%", tauxReussite)));
            document.add(new Paragraph("  - Nombre de notes: " + nombreNotes));
            document.add(new Paragraph("\n"));

            // Grades table
            List<Note> notes = noteService.findByCourseCode(courseCode);

            if (notes.isEmpty()) {
                document.add(new Paragraph("Aucune note enregistrée.").setItalic());
            } else {
                Table table = new Table(UnitValue.createPercentArray(new float[] { 2, 2, 2, 1, 1 }));
                table.setWidth(UnitValue.createPercentValue(100));

                // Headers
                table.addHeaderCell(new Cell().add(new Paragraph("Matricule").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Nom").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Prénom").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Note").setBold()));
                table.addHeaderCell(new Cell().add(new Paragraph("Statut").setBold()));

                // Rows
                for (Note note : notes) {
                    Etudiant etudiant = note.getEtudiant();
                    table.addCell(etudiant.getMatricule());
                    table.addCell(etudiant.getNom());
                    table.addCell(etudiant.getPrenom());
                    table.addCell(String.format("%.2f", note.getValeur()));
                    table.addCell(note.getValeur() >= 10 ? "Réussi" : "Échoué");
                }

                document.add(table);
            }

            // Footer
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Document généré le: " +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .setFontSize(10)
                    .setItalic()
                    .setTextAlignment(TextAlignment.RIGHT));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage(), e);
        }
    }

    /**
     * Generate student list PDF for admin
     */
    public byte[] generateStudentListReport() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfDocument pdfDoc = new PdfDocument(new PdfWriter(baos));
            Document document = new Document(pdfDoc);

            // Header
            document.add(new Paragraph("LISTE DES ÉTUDIANTS")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("\n"));

            List<Etudiant> etudiants = etudiantService.findAll();

            // Statistics
            document.add(new Paragraph("Total: " + etudiants.size() + " étudiants").setBold());
            document.add(new Paragraph("\n"));

            // Table
            Table table = new Table(UnitValue.createPercentArray(new float[] { 2, 2, 2, 3, 2 }));
            table.setWidth(UnitValue.createPercentValue(100));

            // Headers
            table.addHeaderCell(new Cell().add(new Paragraph("Matricule").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Nom").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Prénom").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Email").setBold()));
            table.addHeaderCell(new Cell().add(new Paragraph("Date Inscription").setBold()));

            // Rows
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            for (Etudiant etudiant : etudiants) {
                table.addCell(etudiant.getMatricule());
                table.addCell(etudiant.getNom());
                table.addCell(etudiant.getPrenom());
                table.addCell(etudiant.getEmail());
                table.addCell(etudiant.getDateInscription().format(formatter));
            }

            document.add(table);

            // Footer
            document.add(new Paragraph("\n\n"));
            document.add(new Paragraph("Document généré le: " +
                    LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .setFontSize(10)
                    .setItalic()
                    .setTextAlignment(TextAlignment.RIGHT));

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage(), e);
        }
    }
}
