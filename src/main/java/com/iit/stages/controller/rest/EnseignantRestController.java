package com.iit.stages.controller.rest;

import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.EnseignantResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.model.Enseignant;
import com.iit.stages.service.IEnseignantService;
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
 * API de gestion des enseignants, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/v1/enseignants")
@PreAuthorize("hasRole('ADMIN')")
public class EnseignantRestController {

    private final IEnseignantService enseignantService;

    public EnseignantRestController(IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public PageResponseDTO<EnseignantResponseDTO> rechercher(@RequestParam(defaultValue = "") String motCle,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        Page<Enseignant> resultat = enseignantService.rechercher(motCle, PageRequest.of(page, size));
        List<EnseignantResponseDTO> contenu = new ArrayList<>();
        for (Enseignant enseignant : resultat.getContent()) {
            contenu.add(UtilisateurMapper.toEnseignantDTO(enseignant));
        }
        return PageResponseDTO.de(resultat, contenu);
    }

    @GetMapping("/{id}")
    public EnseignantResponseDTO trouver(@PathVariable Long id) {
        return UtilisateurMapper.toEnseignantDTO(enseignantService.trouverParId(id));
    }

    @PostMapping
    public ResponseEntity<EnseignantResponseDTO> creer(@Valid @RequestBody EnseignantRequestDTO requete) {
        Enseignant enseignant = enseignantService.creer(UtilisateurMapper.toEnseignantEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(UtilisateurMapper.toEnseignantDTO(enseignant));
    }

    @PutMapping("/{id}")
    public EnseignantResponseDTO modifier(@PathVariable Long id, @Valid @RequestBody EnseignantRequestDTO requete) {
        return UtilisateurMapper.toEnseignantDTO(enseignantService.modifier(id, UtilisateurMapper.toEnseignantEntity(requete)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        enseignantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
