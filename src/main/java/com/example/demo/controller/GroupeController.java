package com.example.demo.controller;

import com.example.demo.entity.Etudiant;
import com.example.demo.entity.Groupe;
import com.example.demo.service.EtudiantService;
import com.example.demo.service.GroupeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/groupes")
public class GroupeController {

    private final GroupeService groupeService;
    private final EtudiantService etudiantService;

    public GroupeController(GroupeService groupeService, EtudiantService etudiantService) {
        this.groupeService = groupeService;
        this.etudiantService = etudiantService;
    }

    /**
     * List all groups
     */
    @GetMapping
    public String listGroupes(Model model) {
        List<Groupe> groupes = groupeService.findAll();
        model.addAttribute("groupes", groupes);
        return "admin/groupes";
    }

    /**
     * Show form to create new group
     */
    @GetMapping("/new")
    public String newGroupeForm(Model model) {
        model.addAttribute("groupe", new Groupe());
        model.addAttribute("isEdit", false);
        return "admin/groupe_form";
    }

    /**
     * Save new group
     */
    @PostMapping
    public String saveGroupe(@ModelAttribute Groupe groupe) {
        groupeService.save(groupe);
        return "redirect:/admin/groupes";
    }

    /**
     * Show form to edit existing group
     */
    @GetMapping("/edit/{id}")
    public String editGroupeForm(@PathVariable Long id, Model model) {
        Groupe groupe = groupeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe not found"));
        model.addAttribute("groupe", groupe);
        model.addAttribute("isEdit", true);
        return "admin/groupe_form";
    }

    /**
     * Update existing group
     */
    @PostMapping("/update/{id}")
    public String updateGroupe(@PathVariable Long id, @ModelAttribute Groupe groupe) {
        groupe.setId(id);
        groupeService.save(groupe);
        return "redirect:/admin/groupes";
    }

    /**
     * Delete group
     */
    @GetMapping("/delete/{id}")
    public String deleteGroupe(@PathVariable Long id) {
        groupeService.deleteById(id);
        return "redirect:/admin/groupes";
    }

    /**
     * Manage students in a group
     */
    @GetMapping("/{id}/etudiants")
    public String manageEtudiants(@PathVariable Long id, Model model) {
        Groupe groupe = groupeService.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe not found"));

        List<Etudiant> etudiantsInGroupe = groupeService.getEtudiantsByGroupe(id);
        List<Etudiant> allEtudiants = etudiantService.findAll();

        // Remove students already in group from the available list
        allEtudiants.removeAll(etudiantsInGroupe);

        model.addAttribute("groupe", groupe);
        model.addAttribute("etudiantsInGroupe", etudiantsInGroupe);
        model.addAttribute("availableEtudiants", allEtudiants);

        return "admin/groupe_etudiants";
    }

    /**
     * Add student to group
     */
    @PostMapping("/{id}/add-student")
    public String addStudent(@PathVariable Long id, @RequestParam Long etudiantId) {
        groupeService.addEtudiantToGroupe(id, etudiantId);
        return "redirect:/admin/groupes/" + id + "/etudiants";
    }

    /**
     * Remove student from group
     */
    @PostMapping("/{id}/remove-student")
    public String removeStudent(@PathVariable Long id, @RequestParam Long etudiantId) {
        groupeService.removeEtudiantFromGroupe(id, etudiantId);
        return "redirect:/admin/groupes/" + id + "/etudiants";
    }
}
