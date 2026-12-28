package com.iit.stages.controller.mvc;

import com.iit.stages.model.Utilisateur;
import com.iit.stages.service.IUtilisateurService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Comportements communs à toutes les pages SSR.
 */
@ControllerAdvice(basePackages = "com.iit.stages.controller.mvc")
public class MvcCommun {

    private final IUtilisateurService utilisateurService;

    public MvcCommun(IUtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /** Un champ de formulaire laissé vide devient null, comme dans l'API REST. */
    @InitBinder
    public void convertirChampsVides(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    /** Compte affiché dans l'en-tête de chaque page. */
    @ModelAttribute("compte")
    public Utilisateur compte(Principal principal) {
        return principal == null ? null : utilisateurService.trouverParEmail(principal.getName());
    }

    /** Permet au menu de repérer la rubrique affichée. */
    @ModelAttribute("cheminCourant")
    public String cheminCourant(HttpServletRequest request) {
        return request.getServletPath();
    }
}
