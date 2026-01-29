package com.example.demo.service;

import com.example.demo.entity.Cours;
import com.example.demo.entity.SessionPedagogique;
import com.example.demo.repository.SessionPedagogiqueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class SessionService {

    private final SessionPedagogiqueRepository sessionRepository;

    public SessionService(SessionPedagogiqueRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public List<SessionPedagogique> findAll() {
        return sessionRepository.findAllByOrderByDateDebutDesc();
    }

    public Optional<SessionPedagogique> findById(Long id) {
        return sessionRepository.findById(id);
    }

    public Optional<SessionPedagogique> findByCode(String code) {
        return sessionRepository.findByCode(code);
    }

    public SessionPedagogique save(SessionPedagogique session) {
        return sessionRepository.save(session);
    }

    public void deleteById(Long id) {
        sessionRepository.deleteById(id);
    }

    /**
     * Get the currently active session
     */
    public Optional<SessionPedagogique> getActiveSession() {
        return sessionRepository.findByActiveTrue();
    }

    /**
     * Set a session as active (deactivates all others)
     */
    @Transactional
    public void setActiveSession(Long sessionId) {
        // Deactivate all sessions
        List<SessionPedagogique> allSessions = sessionRepository.findAll();
        for (SessionPedagogique s : allSessions) {
            s.setActive(false);
            sessionRepository.save(s);
        }

        // Activate the selected session
        SessionPedagogique session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        session.setActive(true);
        sessionRepository.save(session);
    }

    /**
     * Get courses for a specific session
     */
    public List<Cours> getCoursesBySession(Long sessionId) {
        SessionPedagogique session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));
        return session.getCours();
    }

    /**
     * Get statistics for a session
     */
    public Map<String, Object> getSessionStatistics(Long sessionId) {
        SessionPedagogique session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("session", session);
        stats.put("nombreCours", session.getCours() != null ? session.getCours().size() : 0);
        // Add more statistics as needed
        return stats;
    }

    public long count() {
        return sessionRepository.count();
    }
}
