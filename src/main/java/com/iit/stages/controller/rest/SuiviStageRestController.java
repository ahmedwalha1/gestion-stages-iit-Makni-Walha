package com.iit.stages.controller.rest;

import com.iit.stages.dto.EtapeProgressionDTO;
import com.iit.stages.dto.LivrableDTO;
import com.iit.stages.dto.ObservationDTO;
import com.iit.stages.dto.ReunionSuiviDTO;
import com.iit.stages.dto.ValidationEtapeRequestDTO;
import com.iit.stages.dto.mapper.SuiviMapper;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;
import com.iit.stages.service.ISuiviStageService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * API du suivi d'un stage : étapes, réunions, observations et livrables.
 * La lecture est ouverte aux personnes concernées par le stage (contrôle fait dans le service).
 */
@RestController
@RequestMapping("/api/v1")
public class SuiviStageRestController {

    private final ISuiviStageService suiviService;

    public SuiviStageRestController(ISuiviStageService suiviService) {
        this.suiviService = suiviService;
    }

    // ------------------------------------------------------------ Étapes de progression

    @GetMapping("/stages/{stageId}/etapes")
    public List<EtapeProgressionDTO> listerEtapes(@PathVariable Long stageId, Principal principal) {
        List<EtapeProgressionDTO> resultat = new ArrayList<>();
        for (EtapeProgression etape : suiviService.listerEtapes(stageId, principal.getName())) {
            resultat.add(SuiviMapper.toEtapeDTO(etape));
        }
        return resultat;
    }

    @PatchMapping("/etapes/{etapeId}/validation")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public EtapeProgressionDTO evaluerEtape(@PathVariable Long etapeId,
                                            @Valid @RequestBody ValidationEtapeRequestDTO requete,
                                            Principal principal) {
        return SuiviMapper.toEtapeDTO(suiviService.evaluerEtape(
                etapeId, principal.getName(), requete.getStatut(), requete.getCommentaire()));
    }

    // ------------------------------------------------------------ Réunions de suivi

    @GetMapping("/stages/{stageId}/reunions")
    public List<ReunionSuiviDTO> listerReunions(@PathVariable Long stageId, Principal principal) {
        return versReunionDTOs(suiviService.listerReunions(stageId, principal.getName()));
    }

    @GetMapping("/reunions")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public List<ReunionSuiviDTO> listerMesReunions(Principal principal) {
        return versReunionDTOs(suiviService.listerReunionsEnseignant(principal.getName()));
    }

    @GetMapping("/reunions/prochaines")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public List<ReunionSuiviDTO> listerProchainesReunions(Principal principal) {
        return versReunionDTOs(suiviService.listerProchainesReunions(principal.getName()));
    }

    @PostMapping("/stages/{stageId}/reunions")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ResponseEntity<ReunionSuiviDTO> planifierReunion(@PathVariable Long stageId,
                                                            @Valid @RequestBody ReunionSuiviDTO requete,
                                                            Principal principal) {
        ReunionSuivi reunion = suiviService.planifierReunion(
                stageId, principal.getName(), SuiviMapper.toReunionEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toReunionDTO(reunion));
    }

    @PutMapping("/reunions/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ReunionSuiviDTO modifierReunion(@PathVariable Long id,
                                           @Valid @RequestBody ReunionSuiviDTO requete,
                                           Principal principal) {
        return SuiviMapper.toReunionDTO(suiviService.modifierReunion(
                id, principal.getName(), SuiviMapper.toReunionEntity(requete)));
    }

    @DeleteMapping("/reunions/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ResponseEntity<Void> supprimerReunion(@PathVariable Long id, Principal principal) {
        suiviService.supprimerReunion(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------ Observations et recommandations

    @GetMapping("/stages/{stageId}/observations")
    public List<ObservationDTO> listerObservations(@PathVariable Long stageId, Principal principal) {
        List<ObservationDTO> resultat = new ArrayList<>();
        for (Observation observation : suiviService.listerObservations(stageId, principal.getName())) {
            resultat.add(SuiviMapper.toObservationDTO(observation));
        }
        return resultat;
    }

    @PostMapping("/stages/{stageId}/observations")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ResponseEntity<ObservationDTO> ajouterObservation(@PathVariable Long stageId,
                                                             @Valid @RequestBody ObservationDTO requete,
                                                             Principal principal) {
        Observation observation = suiviService.ajouterObservation(
                stageId, principal.getName(), SuiviMapper.toObservationEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toObservationDTO(observation));
    }

    @DeleteMapping("/observations/{id}")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ResponseEntity<Void> supprimerObservation(@PathVariable Long id, Principal principal) {
        suiviService.supprimerObservation(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // ------------------------------------------------------------ Livrables

    @GetMapping("/stages/{stageId}/livrables")
    public List<LivrableDTO> listerLivrables(@PathVariable Long stageId, Principal principal) {
        List<LivrableDTO> resultat = new ArrayList<>();
        for (Livrable livrable : suiviService.listerLivrables(stageId, principal.getName())) {
            resultat.add(SuiviMapper.toLivrableDTO(livrable));
        }
        return resultat;
    }

    @PostMapping("/stages/{stageId}/livrables")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<LivrableDTO> deposerLivrable(@PathVariable Long stageId,
                                                       @Valid @RequestBody LivrableDTO requete,
                                                       Principal principal) {
        Livrable livrable = suiviService.deposerLivrable(
                stageId, principal.getName(), SuiviMapper.toLivrableEntity(requete));
        return ResponseEntity.status(HttpStatus.CREATED).body(SuiviMapper.toLivrableDTO(livrable));
    }

    @DeleteMapping("/livrables/{id}")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Void> supprimerLivrable(@PathVariable Long id, Principal principal) {
        suiviService.supprimerLivrable(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    private List<ReunionSuiviDTO> versReunionDTOs(List<ReunionSuivi> reunions) {
        List<ReunionSuiviDTO> resultat = new ArrayList<>();
        for (ReunionSuivi reunion : reunions) {
            resultat.add(SuiviMapper.toReunionDTO(reunion));
        }
        return resultat;
    }
}
