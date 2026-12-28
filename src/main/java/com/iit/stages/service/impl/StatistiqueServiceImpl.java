package com.iit.stages.service.impl;

import com.iit.stages.dto.StatistiquesDTO;
import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutStage;
import com.iit.stages.repository.EnseignantRepository;
import com.iit.stages.repository.EntrepriseRepository;
import com.iit.stages.repository.EtapeProgressionRepository;
import com.iit.stages.repository.EtudiantRepository;
import com.iit.stages.repository.StageRepository;
import com.iit.stages.service.IStatistiqueService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Les totaux et répartitions sont calculés par la base de données (COUNT, AVG, GROUP BY).
 */
@Service
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final StageRepository stageRepository;
    private final EtapeProgressionRepository etapeRepository;

    public StatistiqueServiceImpl(EtudiantRepository etudiantRepository,
                                  EnseignantRepository enseignantRepository,
                                  EntrepriseRepository entrepriseRepository,
                                  StageRepository stageRepository,
                                  EtapeProgressionRepository etapeRepository) {
        this.etudiantRepository = etudiantRepository;
        this.enseignantRepository = enseignantRepository;
        this.entrepriseRepository = entrepriseRepository;
        this.stageRepository = stageRepository;
        this.etapeRepository = etapeRepository;
    }

    @Override
    public StatistiquesDTO calculer() {
        StatistiquesDTO stats = new StatistiquesDTO();
        stats.setTotalEtudiants(etudiantRepository.count());
        stats.setTotalEnseignants(enseignantRepository.count());
        stats.setTotalEntreprises(entrepriseRepository.count());
        stats.setTotalStages(stageRepository.count());
        stats.setStagesSansEncadrant(stageRepository.countByEnseignantIsNull());
        stats.setAvancementMoyen(Math.round(stageRepository.calculerAvancementMoyen()));
        stats.setEtapesValidees(etapeRepository.countByStatut(StatutEtape.VALIDEE));
        stats.setEtapesTotal(etapeRepository.count());
        stats.setStagesParStatut(compterParStatut());
        stats.setStagesParEntreprise(versMap(stageRepository.compterParEntreprise()));
        stats.setStagesParFiliere(versMap(stageRepository.compterParFiliere()));
        return stats;
    }

    /** Un GROUP BY ne renvoie pas les statuts absents : on part de zéro pour tous les afficher. */
    private Map<String, Long> compterParStatut() {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (StatutStage statut : StatutStage.values()) {
            resultat.put(statut.getLibelle(), 0L);
        }
        for (Object[] ligne : stageRepository.compterParStatut()) {
            StatutStage statut = (StatutStage) ligne[0];
            resultat.put(statut.getLibelle(), (Long) ligne[1]);
        }
        return resultat;
    }

    private Map<String, Long> versMap(List<Object[]> lignes) {
        Map<String, Long> resultat = new LinkedHashMap<>();
        for (Object[] ligne : lignes) {
            resultat.put((String) ligne[0], (Long) ligne[1]);
        }
        return resultat;
    }
}
