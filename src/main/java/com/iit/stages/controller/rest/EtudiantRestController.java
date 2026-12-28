package com.iit.stages.controller.rest;

import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.EtudiantResponseDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.model.Etudiant;
import com.iit.stages.service.IEtudiantService;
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
 * API de gestion des étudiants, réservée à l'administrateur.
 */
@RestController
@RequestMapping("/api/v1/etudiants")
@PreAuthorize("hasRole('ADMIN')")
public class EtudiantRestController {

    private final IEtudiantService etudiantService;

    public EtudiantRestController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public PageResponseDTO<EtudiantResponseDTO> rechercher(@RequestParam(defaultValue = "") String motCle,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        Page<Etudiant> resultat = etudiantService.rechercher(motCle, PageRequest.of(page, size));
        List<EtudiantResponseDTO> contenu = new ArrayList<>();
        for (Etudiant etudiant : resultat.getContent()) {
            contenu.add(UtilisateurMapper.toEtudiantDTO(etudiant));
        }
        return PageResponseDTO.de(resultat, contenu);
    }

    @GetMapping("/{id}")
    public EtudiantResponseDTO trouver(@PathVariable Long id) {
        return UtilisateurMapper.toEtudiantDTO(etudiantService.trouverParId(id));
    }

    @PostMapping
    public ResponseEntity<EtudiantResponseDTO> creer(@Valid @RequestBody EtudiantRequestDTO requete) {
        Etudiant etudiant = etudiantService.creer(UtilisateurMapper.toEtudiantEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(UtilisateurMapper.toEtudiantDTO(etudiant));
    }

    @PutMapping("/{id}")
    public EtudiantResponseDTO modifier(@PathVariable Long id, @Valid @RequestBody EtudiantRequestDTO requete) {
        return UtilisateurMapper.toEtudiantDTO(etudiantService.modifier(id, UtilisateurMapper.toEtudiantEntity(requete)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        etudiantService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
