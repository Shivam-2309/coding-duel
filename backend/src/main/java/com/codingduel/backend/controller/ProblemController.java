package com.codingduel.backend.controller;

import com.codingduel.backend.model.Platform;
import com.codingduel.backend.model.Problem;
import com.codingduel.backend.service.ProblemService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    public List<Problem> search(
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) Integer maxRating,
            @RequestParam(required = false) String tag,
            @RequestParam(defaultValue = "50") int limit) {
        return problemService.search(platform, minRating, maxRating, tag, limit);
    }

    @GetMapping("/random")
    public ResponseEntity<Problem> random(
            @RequestParam(required = false) Platform platform,
            @RequestParam(required = false) Integer minRating,
            @RequestParam(required = false) Integer maxRating) {
        return ResponseEntity.of(problemService.random(platform, minRating, maxRating));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Problem> getById(@PathVariable String id) {
        return ResponseEntity.of(problemService.findById(id));
    }
}
