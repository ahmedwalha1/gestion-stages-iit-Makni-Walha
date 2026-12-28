package com.iit.stages.controller.mvc;

import com.iit.stages.exception.BusinessException;
import com.iit.stages.model.Stage;
import com.iit.stages.service.IEnseignantService;
import com.iit.stages.service.IStageService;
import com.iit.stages.service.IStatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Tableau de bord, statistiques et affectation des enseignants.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final IStatistiqueService statistiqueService;
    private final IStageService stageService;
    private final IEnseignantService enseignantService;

    public AdminController(IStatistiqueService statistiqueService, IStageService stageService,
                           IEnseignantService enseignantService) {
        this.statistiqueService = statistiqueService;
        this.stageService = stageService;
        this.enseignantService = enseignantService;
    }

    @GetMapping("/dashboard")
    public String tableauDeBord(Model model) {
        model.addAttribute("stats", statistiqueService.calculer());
        model.addAttribute("stages", stageService.listerAffectables());
        return "admin/dashboard";
    }

    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("stats", statistiqueService.calculer());
        return "admin/statistiques";
    }

    @GetMapping("/affectations")
    public String affectations(Model model) {
        model.addAttribute("stages", stageService.listerAffectables());
        model.addAttribute("enseignants", enseignantService.listerTous());
        return "admin/affectations";
    }

    @PostMapping("/affectations")
    public String affecter(@RequestParam Long stageId,
                           @RequestParam(required = false) Long enseignantId,
                           RedirectAttributes redirection) {
        if (enseignantId == null) {
            redirection.addFlashAttribute("erreur", "Sélectionnez un enseignant avant d'enregistrer");
            return "redirect:/admin/affectations";
        }
        try {
            Stage stage = stageService.affecterEnseignant(stageId, enseignantId);
            redirection.addFlashAttribute("succes", stage.getEnseignant().getNomComplet()
                    + " encadre maintenant " + stage.getEtudiant().getNomComplet());
        } catch (BusinessException ex) {
            redirection.addFlashAttribute("erreur", ex.getMessage());
        }
        return "redirect:/admin/affectations";
    }
}
