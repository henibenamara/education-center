package com.example.demo.controller;

import com.example.demo.entity.Cours;
import com.example.demo.service.CoursService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/cours")
public class CoursRestController {

    private final CoursService coursService;

    public CoursRestController(CoursService coursService) {
        this.coursService = coursService;
    }

    @GetMapping
    public List<Cours> getAllCours() {
        return coursService.findAll();
    }

    @GetMapping("/{code}")
    public Optional<Cours> getCoursByCode(@PathVariable String code) {
        return coursService.findByCode(code);
    }
}
