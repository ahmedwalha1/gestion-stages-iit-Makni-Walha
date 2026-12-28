package com.iit.stages.controller.mvc;

import com.iit.stages.dto.EntrepriseRequestDTO;
import com.iit.stages.dto.mapper.EntrepriseMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.service.IEntrepriseService;
import jakarta.validation.Valid;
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
 * Pages de gestion des entreprises.
 */
@Controller
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseController {

    private static final int TAILLE_PAGE = 10;
    private static final String LISTE = "redirect:/admin/entreprises";
    private static final String FORMULAIRE = "admin/entreprises/formulaire";

    private final IEntrepriseService entrepriseService;

    public AdminEntrepriseController(IEntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", entrepriseService.rechercher(motCle, PageRequest.of(Math.max(page, 0), TAILLE_PAGE)));
        model.addAttribute("motCle", motCle);
        return "admin/entreprises/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new EntrepriseRequestDTO());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("formulaire") EntrepriseRequestDTO formulaire, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            entrepriseService.creer(EntrepriseMapper.toEntity(formulaire));
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Entreprise ajoutée");
        return LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("formulaire", EntrepriseMapper.toRequestDTO(entrepriseService.trouverParId(id)));
        model.addAttribute("id", id);
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("formulaire") EntrepriseRequestDTO formulaire, BindingResult resultat,
                              Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            entrepriseService.modifier(id, EntrepriseMapper.toEntity(formulaire));
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Modifications enregistrées");
        return LISTE;
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, RedirectAttributes redirection) {
        try {
            entrepriseService.supprimer(id);
            redirection.addFlashAttribute("succes", "Entreprise supprimée");
        } catch (BusinessException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
