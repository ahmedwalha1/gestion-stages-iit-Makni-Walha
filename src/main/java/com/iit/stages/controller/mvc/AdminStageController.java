package com.iit.stages.controller.mvc;

import com.iit.stages.dto.StageRequestDTO;
import com.iit.stages.dto.mapper.StageMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.model.Stage;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IEntrepriseService;
import com.iit.stages.service.IEtudiantService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.ISuiviStageService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pages de consultation et de gestion des stages.
 */
@Controller
@RequestMapping("/admin/stages")
public class AdminStageController {

    private static final int TAILLE_PAGE = 10;

    private final IStageService stageService;
    private final ISuiviStageService suiviService;
    private final IEtudiantService etudiantService;
    private final IEnseignantService enseignantService;
    private final IEntrepriseService entrepriseService;

    public AdminStageController(IStageService stageService, ISuiviStageService suiviService,
                                IEtudiantService etudiantService, IEnseignantService enseignantService,
                                IEntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.suiviService = suiviService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(required = false) StatutStage statut,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page",
                stageService.rechercher(motCle, statut, PageRequest.of(Math.max(page, 0), TAILLE_PAGE)));
        model.addAttribute("motCle", motCle);
        model.addAttribute("statut", statut);
        model.addAttribute("statuts", StatutStage.values());
        return "admin/stages/liste";
    }

    @GetMapping("/{id}")
    public String consulter(@PathVariable Long id, Principal principal, Model model) {
        String email = principal.getName();
        model.addAttribute("stage", stageService.consulter(id, email));
        model.addAttribute("reunions", suiviService.listerReunions(id, email));
        model.addAttribute("observations", suiviService.listerObservations(id, email));
        model.addAttribute("livrables", suiviService.listerLivrables(id, email));
        return "admin/stages/detail";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new StageRequestDTO());
        return afficherFormulaire(model);
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("formulaire") StageRequestDTO formulaire, BindingResult resultat,
                        Model model, RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return afficherFormulaire(model);
        }
        try {
            Stage stage = stageService.creer(StageMapper.toEntity(formulaire));
            redirection.addFlashAttribute("succes", "Stage créé avec ses cinq étapes de progression");
            return "redirect:/admin/stages/" + stage.getId();
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return afficherFormulaire(model);
        }
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Principal principal, Model model) {
        model.addAttribute("id", id);
        model.addAttribute("formulaire", StageMapper.toRequestDTO(stageService.consulter(id, principal.getName())));
        return afficherFormulaire(model);
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("formulaire") StageRequestDTO formulaire, BindingResult resultat,
                              Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (resultat.hasErrors()) {
            return afficherFormulaire(model);
        }
        try {
            stageService.modifier(id, StageMapper.toEntity(formulaire));
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return afficherFormulaire(model);
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        stageService.supprimer(id);
        redirection.addFlashAttribute("succes", "Stage supprimé");
        return "redirect:/admin/stages";
    }

    /** Les listes déroulantes doivent être rechargées à chaque affichage du formulaire. */
    private String afficherFormulaire(Model model) {
        model.addAttribute("etudiants", etudiantService.listerTous());
        model.addAttribute("enseignants", enseignantService.listerTous());
        model.addAttribute("entreprises", entrepriseService.listerToutes());
        return "admin/stages/formulaire";
    }
}
