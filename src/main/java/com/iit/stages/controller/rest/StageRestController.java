package com.iit.stages.controller.rest;

import com.iit.stages.dto.AffectationRequestDTO;
import com.iit.stages.dto.AvancementRequestDTO;
import com.iit.stages.dto.PageResponseDTO;
import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.dto.StageResponseDTO;
import com.iit.stages.dto.mapper.StageMapper;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.service.IStageService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API des stages. {@code @PreAuthorize} contrôle le rôle ;
 * le service contrôle ensuite que le stage concerne bien l'utilisateur connecté.
 */
@RestController
@RequestMapping("/api/v1/stages")
public class StageRestController {

    private final IStageService stageService;

    public StageRestController(IStageService stageService) {
        this.stageService = stageService;
    }

    // ------------------------------------------------------------ Administrateur

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponseDTO<StageResponseDTO> rechercher(@RequestParam(defaultValue = "") String motCle,
                                                        @RequestParam(required = false) StatutStage statut,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "10") int size) {
        Page<Stage> resultat = stageService.rechercher(motCle, statut, PageRequest.of(page, size));
        return PageResponseDTO.de(resultat, StageMapper.toDTOs(resultat.getContent()));
    }

    @GetMapping("/affectables")
    @PreAuthorize("hasRole('ADMIN')")
    public List<StageResponseDTO> listerAffectables() {
        return StageMapper.toDTOs(stageService.listerAffectables());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StageResponseDTO> creer(@Valid @RequestBody StageRequestDTO requete) {
        Stage stage = stageService.creer(StageMapper.toEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(StageMapper.toDTO(stage));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StageResponseDTO modifier(@PathVariable Long id, @Valid @RequestBody StageRequestDTO requete) {
        return StageMapper.toDTO(stageService.modifier(id, StageMapper.toEntity(requete)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        stageService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/affectation")
    @PreAuthorize("hasRole('ADMIN')")
    public StageResponseDTO affecterEnseignant(@PathVariable Long id,
                                               @Valid @RequestBody AffectationRequestDTO requete) {
        return StageMapper.toDTO(stageService.affecterEnseignant(id, requete.getEnseignantId()));
    }

    // ------------------------------------------------------------ Enseignant

    @GetMapping("/mes-etudiants")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public List<StageResponseDTO> listerMesEtudiants(Principal principal) {
        return StageMapper.toDTOs(stageService.listerParEnseignant(principal.getName()));
    }

    // ------------------------------------------------------------ Étudiant

    @GetMapping("/mon-stage")
    @PreAuthorize("hasRole('ETUDIANT')")
    public StageResponseDTO consulterMonStage(Principal principal) {
        return StageMapper.toDTO(stageService.trouverStageEtudiant(principal.getName()));
    }

    @PatchMapping("/{id}/avancement")
    @PreAuthorize("hasRole('ETUDIANT')")
    public StageResponseDTO declarerAvancement(@PathVariable Long id,
                                               @Valid @RequestBody AvancementRequestDTO requete,
                                               Principal principal) {
        return StageMapper.toDTO(stageService.declarerAvancement(
                id, principal.getName(), requete.getPourcentage(), requete.getCommentaire()));
    }

    // ------------------------------------------------------------ Les trois rôles

    @GetMapping("/{id}")
    public StageResponseDTO consulter(@PathVariable Long id, Principal principal) {
        return StageMapper.toDTO(stageService.consulter(id, principal.getName()));
    }
}
