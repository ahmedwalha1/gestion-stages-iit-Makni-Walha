package com.iit.stages.controller.rest;

import com.iit.stages.dto.EntrepriseRequestDTO;
import com.iit.stages.dto.EntrepriseResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.EntrepriseMapper;
import com.iit.stages.model.Entreprise;
import com.iit.stages.service.IEntrepriseService;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API de gestion des entreprises d'accueil, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/v1/entreprises")
@PreAuthorize("hasRole('ADMIN')")
public class EntrepriseRestController {

    private final IEntrepriseService entrepriseService;

    public EntrepriseRestController(IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public PageResponseDTO<EntrepriseResponseDTO> rechercher(@RequestParam(defaultValue = "") String motCle,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        Page<Entreprise> resultat = entrepriseService.rechercher(motCle, PageRequest.of(page, size));
        List<EntrepriseResponseDTO> contenu = new ArrayList<>();
        for (Entreprise entreprise : resultat.getContent()) {
            contenu.add(EntrepriseMapper.toDTO(entreprise));
        }
        return PageResponseDTO.de(resultat, contenu);
    }

    @GetMapping("/{id}")
    public EntrepriseResponseDTO trouver(@PathVariable Long id) {
        return EntrepriseMapper.toDTO(entrepriseService.trouverParId(id));
    }

    @PostMapping
    public ResponseEntity<EntrepriseResponseDTO> creer(@Valid @RequestBody EntrepriseRequestDTO requete) {
        Entreprise entreprise = entrepriseService.creer(EntrepriseMapper.toEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(EntrepriseMapper.toDTO(entreprise));
    }

    @PutMapping("/{id}")
    public EntrepriseResponseDTO modifier(@PathVariable Long id, @Valid @RequestBody EntrepriseRequestDTO requete) {
        return EntrepriseMapper.toDTO(entrepriseService.modifier(id, EntrepriseMapper.toEntity(requete)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        entrepriseService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
