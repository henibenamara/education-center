package com.example.demo.controller;

import com.example.demo.entity.Seance;
import com.example.demo.service.CoursService;
import com.example.demo.service.FormateurService;
import com.example.demo.service.GroupeService;
import com.example.demo.service.SeanceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/seances")
public class SeanceController {

    private final SeanceService seanceService;
    private final CoursService coursService;
    private final FormateurService formateurService;
    private final GroupeService groupeService;

    public SeanceController(SeanceService seanceService, CoursService coursService,
            FormateurService formateurService, GroupeService groupeService) {
        this.seanceService = seanceService;
        this.coursService = coursService;
        this.formateurService = formateurService;
        this.groupeService = groupeService;
    }

    @GetMapping
    public String listSeances(Model model) {
        List<Seance> seances = seanceService.findAll();
        model.addAttribute("seances", seances);
        return "admin/seances";
    }

    @GetMapping("/new")
    public String newSeanceForm(Model model) {
        model.addAttribute("seance", new Seance());
        model.addAttribute("coursList", coursService.findAll());
        model.addAttribute("formateurs", formateurService.findAll());
        model.addAttribute("groupes", groupeService.findAll());
        model.addAttribute("isEdit", false);
        return "admin/seance_form";
    }

    @PostMapping
    public String saveSeance(@ModelAttribute Seance seance, RedirectAttributes redirectAttributes) {
        try {
            seanceService.save(seance);
            redirectAttributes.addFlashAttribute("success", "Séance enregistrée avec succès.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/seances/new"; // In real app, redirect back with input data
        }
        return "redirect:/admin/seances";
    }

    @GetMapping("/edit/{id}")
    public String editSeanceForm(@PathVariable Long id, Model model) {
        Seance seance = seanceService.findById(id)
                .orElseThrow(() -> new RuntimeException("Seance not found"));
        model.addAttribute("seance", seance);
        model.addAttribute("coursList", coursService.findAll());
        model.addAttribute("formateurs", formateurService.findAll());
        model.addAttribute("groupes", groupeService.findAll());
        model.addAttribute("isEdit", true);
        return "admin/seance_form";
    }

    @PostMapping("/update/{id}")
    public String updateSeance(@PathVariable Long id, @ModelAttribute Seance seance,
            RedirectAttributes redirectAttributes) {
        seance.setId(id);
        try {
            seanceService.save(seance);
            redirectAttributes.addFlashAttribute("success", "Séance mise à jour avec succès.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/seances/edit/" + id;
        }
        return "redirect:/admin/seances";
    }

    @GetMapping("/delete/{id}")
    public String deleteSeance(@PathVariable Long id) {
        seanceService.deleteById(id);
        return "redirect:/admin/seances";
    }
}
