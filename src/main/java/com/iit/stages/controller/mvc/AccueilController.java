package com.iit.stages.controller.mvc;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Accueil après connexion. L'interface SSR est celle de l'administrateur ;
 * l'enseignant et l'étudiant sont orientés vers l'interface CSR.
 */
@Controller
public class AccueilController {

    private final String adresseCsr;

    public AccueilController(@Value("${app.csr.url}") String adresseCsr) {
        this.adresseCsr = adresseCsr;
    }

    @GetMapping("/login")
    public String connexion(Model model) {
        model.addAttribute("adresseCsr", adresseCsr);
        return "login";
    }

    @GetMapping({"/", "/dashboard"})
    public String accueil(HttpServletRequest request, Model model) {
        if (request.isUserInRole("ADMIN")) {
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("adresseCsr", adresseCsr);
        return "espace-csr";
    }

    /** Spring Security transmet ici les accès refusés, quelle que soit la méthode HTTP. */
    @RequestMapping("/acces-refuse")
    public String accesRefuse() {
        return "error/403";
    }
}
