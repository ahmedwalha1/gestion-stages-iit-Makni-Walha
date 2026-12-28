package com.iit.stages.controller.mvc;

import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.service.IEnseignantService;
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
 * Pages de gestion des enseignants.
 */
@Controller
@RequestMapping("/admin/enseignants")
public class AdminEnseignantController {

    private static final int TAILLE_PAGE = 10;
    private static final String LISTE = "redirect:/admin/enseignants";
    private static final String FORMULAIRE = "admin/enseignants/formulaire";

    private final IEnseignantService enseignantService;

    public AdminEnseignantController(IEnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", enseignantService.rechercher(motCle, PageRequest.of(Math.max(page, 0), TAILLE_PAGE)));
        model.addAttribute("motCle", motCle);
        return "admin/enseignants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new EnseignantRequestDTO());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("formulaire") EnseignantRequestDTO formulaire, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            enseignantService.creer(UtilisateurMapper.toEnseignantEntity(formulaire));
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Enseignant ajouté");
        return LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("formulaire", UtilisateurMapper.toRequestDTO(enseignantService.trouverParId(id)));
        model.addAttribute("id", id);
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("formulaire") EnseignantRequestDTO formulaire, BindingResult resultat,
                              Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            enseignantService.modifier(id, UtilisateurMapper.toEnseignantEntity(formulaire));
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
            enseignantService.supprimer(id);
            redirection.addFlashAttribute("succes", "Enseignant supprimé");
        } catch (BusinessException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
