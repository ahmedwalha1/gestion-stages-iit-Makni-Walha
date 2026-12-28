package com.iit.stages.controller.mvc;

import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.exception.BusinessException;
import com.iit.stages.service.IEtudiantService;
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
 * Pages de gestion des etudiants.
 */
@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {

    private static final int TAILLE_PAGE = 10;
    private static final String LISTE = "redirect:/admin/etudiants";
    private static final String FORMULAIRE = "admin/etudiants/formulaire";

    private final IEtudiantService etudiantService;

    public AdminEtudiantController(IEtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    @GetMapping
    public String lister(@RequestParam(defaultValue = "") String motCle,
                         @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", etudiantService.rechercher(motCle, PageRequest.of(Math.max(page, 0), TAILLE_PAGE)));
        model.addAttribute("motCle", motCle);
        return "admin/etudiants/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("formulaire", new EtudiantRequestDTO());
        return FORMULAIRE;
    }

    @PostMapping
    public String creer(@Valid @ModelAttribute("formulaire") EtudiantRequestDTO formulaire, BindingResult resultat,
                        RedirectAttributes redirection) {
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            etudiantService.creer(UtilisateurMapper.toEtudiantEntity(formulaire));
        } catch (BusinessException ex) {
            resultat.reject("metier", ex.getMessage());
            return FORMULAIRE;
        }
        redirection.addFlashAttribute("succes", "Étudiant ajouté");
        return LISTE;
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("formulaire", UtilisateurMapper.toRequestDTO(etudiantService.trouverParId(id)));
        model.addAttribute("id", id);
        return FORMULAIRE;
    }

    @PostMapping("/{id}")
    public String enregistrer(@PathVariable Long id,
                              @Valid @ModelAttribute("formulaire") EtudiantRequestDTO formulaire, BindingResult resultat,
                              Model model, RedirectAttributes redirection) {
        model.addAttribute("id", id);
        if (resultat.hasErrors()) {
            return FORMULAIRE;
        }
        try {
            etudiantService.modifier(id, UtilisateurMapper.toEtudiantEntity(formulaire));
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
            etudiantService.supprimer(id);
            redirection.addFlashAttribute("succes", "Étudiant supprimé");
        } catch (BusinessException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return LISTE;
    }
}
