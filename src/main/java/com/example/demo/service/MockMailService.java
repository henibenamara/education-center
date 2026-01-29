package com.example.demo.service;

import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Cours;
import com.example.demo.entity.Formateur;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mock Email Service for development and testing
 * In production, this would be replaced with real email sending using
 * JavaMailSender
 */
@Service
public class MockMailService {

    private static final Logger logger = LoggerFactory.getLogger(MockMailService.class);

    /**
     * Send enrollment confirmation email to student
     */
    public void sendEnrollmentConfirmation(Etudiant etudiant, Cours cours) {
        String to = etudiant.getEmail();
        String subject = "Confirmation d'inscription - " + cours.getTitre();
        String body = String.format(
                "Bonjour %s %s,\n\n" +
                        "Votre inscription au cours '%s' (Code: %s) a été confirmée.\n\n" +
                        "Formateur: %s\n" +
                        "Description: %s\n\n" +
                        "Cordialement,\n" +
                        "L'équipe pédagogique",
                etudiant.getPrenom(),
                etudiant.getNom(),
                cours.getTitre(),
                cours.getCode(),
                cours.getFormateur().getNom(),
                cours.getDescription());

        logEmail(to, subject, body);
    }

    /**
     * Notify formateur when a student enrolls in their course
     */
    public void notifyFormateurOfEnrollment(Formateur formateur, Etudiant etudiant, Cours cours) {
        String to = formateur.getEmail();
        String subject = "Nouvelle inscription - " + cours.getTitre();
        String body = String.format(
                "Bonjour %s,\n\n" +
                        "L'étudiant %s %s (Matricule: %s) s'est inscrit à votre cours '%s'.\n\n" +
                        "Email de l'étudiant: %s\n\n" +
                        "Cordialement,\n" +
                        "Système de gestion",
                formateur.getNom(),
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getMatricule(),
                cours.getTitre(),
                etudiant.getEmail());

        logEmail(to, subject, body);
    }

    /**
     * Notify formateur when a student unenrolls from their course
     */
    public void notifyFormateurOfUnenrollment(Formateur formateur, Etudiant etudiant, Cours cours) {
        String to = formateur.getEmail();
        String subject = "Désinscription - " + cours.getTitre();
        String body = String.format(
                "Bonjour %s,\n\n" +
                        "L'étudiant %s %s (Matricule: %s) s'est désinscrit de votre cours '%s'.\n\n" +
                        "Cordialement,\n" +
                        "Système de gestion",
                formateur.getNom(),
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getMatricule(),
                cours.getTitre());

        logEmail(to, subject, body);
    }

    /**
     * Send grade notification to student
     */
    public void notifyStudentOfGrade(Etudiant etudiant, Cours cours, double grade) {
        String to = etudiant.getEmail();
        String subject = "Nouvelle note disponible - " + cours.getTitre();
        String body = String.format(
                "Bonjour %s %s,\n\n" +
                        "Une nouvelle note a été enregistrée pour le cours '%s':\n\n" +
                        "Note: %.2f / 20\n" +
                        "Statut: %s\n\n" +
                        "Vous pouvez consulter votre relevé de notes complet sur votre espace étudiant.\n\n" +
                        "Cordialement,\n" +
                        "L'équipe pédagogique",
                etudiant.getPrenom(),
                etudiant.getNom(),
                cours.getTitre(),
                grade,
                grade >= 10 ? "Réussi ✓" : "Échoué ✗");

        logEmail(to, subject, body);
    }

    /**
     * Send welcome email to new student
     */
    public void sendWelcomeEmail(Etudiant etudiant) {
        String to = etudiant.getEmail();
        String subject = "Bienvenue au Centre de Formation";
        String body = String.format(
                "Bonjour %s %s,\n\n" +
                        "Bienvenue au Centre de Formation!\n\n" +
                        "Votre compte a été créé avec succès.\n" +
                        "Matricule: %s\n" +
                        "Email: %s\n\n" +
                        "Vous pouvez maintenant vous connecter à votre espace étudiant pour:\n" +
                        "- Consulter les cours disponibles\n" +
                        "- Vous inscrire aux cours\n" +
                        "- Suivre vos notes et votre moyenne\n\n" +
                        "Cordialement,\n" +
                        "L'équipe pédagogique",
                etudiant.getPrenom(),
                etudiant.getNom(),
                etudiant.getMatricule(),
                etudiant.getEmail());

        logEmail(to, subject, body);
    }

    /**
     * Log email instead of sending (Mock implementation)
     * In production, this would use JavaMailSender
     */
    private void logEmail(String to, String subject, String body) {
        logger.info("=".repeat(80));
        logger.info("📧 MOCK EMAIL SENT");
        logger.info("To: {}", to);
        logger.info("Subject: {}", subject);
        logger.info("-".repeat(80));
        logger.info("Body:\n{}", body);
        logger.info("=".repeat(80));
    }
}
