package com.example.demo.controller;

import com.example.demo.entity.SessionPedagogique;
import com.example.demo.service.SessionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    /**
     * List all sessions
     */
    @GetMapping
    public String listSessions(Model model) {
        List<SessionPedagogique> sessions = sessionService.findAll();
        model.addAttribute("sessions", sessions);
        return "admin/sessions";
    }

    /**
     * Show form to create new session
     */
    @GetMapping("/new")
    public String newSessionForm(Model model) {
        model.addAttribute("sessionPedago", new SessionPedagogique());
        model.addAttribute("isEdit", false);
        return "admin/session_form";
    }

    /**
     * Save new session
     */
    @PostMapping
    public String saveSession(@ModelAttribute SessionPedagogique session) {
        sessionService.save(session);
        return "redirect:/admin/sessions";
    }

    /**
     * Show form to edit existing session
     */
    @GetMapping("/edit/{id}")
    public String editSessionForm(@PathVariable Long id, Model model) {
        SessionPedagogique session = sessionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        model.addAttribute("sessionPedago", session);
        model.addAttribute("isEdit", true);
        return "admin/session_form";
    }

    /**
     * Update existing session
     */
    @PostMapping("/update/{id}")
    public String updateSession(@PathVariable Long id, @ModelAttribute SessionPedagogique session) {
        session.setId(id);
        sessionService.save(session);
        return "redirect:/admin/sessions";
    }

    /**
     * Set session as active
     */
    @PostMapping("/activate/{id}")
    public String activateSession(@PathVariable Long id) {
        sessionService.setActiveSession(id);
        return "redirect:/admin/sessions";
    }

    /**
     * Delete session
     */
    @GetMapping("/delete/{id}")
    public String deleteSession(@PathVariable Long id) {
        sessionService.deleteById(id);
        return "redirect:/admin/sessions";
    }
}
