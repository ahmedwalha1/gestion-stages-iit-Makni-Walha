package com.iit.stages.controller.rest;

import com.iit.stages.dto.StatistiquesDTO;
import com.iit.stages.service.IStatistiqueService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API des statistiques des stages, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/v1/statistiques")
@PreAuthorize("hasRole('ADMIN')")
public class StatistiqueRestController {

    private final IStatistiqueService statistiqueService;

    public StatistiqueRestController(IStatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    @GetMapping
    public StatistiquesDTO calculer() {
        return statistiqueService.calculer();
    }
}
