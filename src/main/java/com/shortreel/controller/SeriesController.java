package com.shortreel.controller;

import com.shortreel.model.Series;
import com.shortreel.repository.SeriesRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/series")
public class SeriesController {

    private final SeriesRepository seriesRepo;

    public SeriesController(SeriesRepository seriesRepo) {
        this.seriesRepo = seriesRepo;
    }

    @GetMapping
    public List<Series> listAll() {
        return seriesRepo.findAll();
    }

    @GetMapping("/{id}")
    public Series get(@PathVariable Long id) {
        return seriesRepo.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "series not found"));
    }
}
