package com.iit.stages.dto;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Statistiques des stages, partagées par le tableau de bord SSR et l'API REST.
 * Les clés des répartitions sont les libellés à afficher.
 */
public class StatistiquesDTO {

    private long totalEtudiants;
    private long totalEnseignants;
    private long totalEntreprises;
    private long totalStages;
    private long stagesSansEncadrant;
    private long avancementMoyen;
    private long etapesValidees;
    private long etapesTotal;
    private Map<String, Long> stagesParStatut = new LinkedHashMap<>();
    private Map<String, Long> stagesParEntreprise = new LinkedHashMap<>();
    private Map<String, Long> stagesParFiliere = new LinkedHashMap<>();

    public StatistiquesDTO() {
    }

    public long getTotalEtudiants() {
        return totalEtudiants;
    }

    public void setTotalEtudiants(long totalEtudiants) {
        this.totalEtudiants = totalEtudiants;
    }

    public long getTotalEnseignants() {
        return totalEnseignants;
    }

    public void setTotalEnseignants(long totalEnseignants) {
        this.totalEnseignants = totalEnseignants;
    }

    public long getTotalEntreprises() {
        return totalEntreprises;
    }

    public void setTotalEntreprises(long totalEntreprises) {
        this.totalEntreprises = totalEntreprises;
    }

    public long getTotalStages() {
        return totalStages;
    }

    public void setTotalStages(long totalStages) {
        this.totalStages = totalStages;
    }

    public long getStagesSansEncadrant() {
        return stagesSansEncadrant;
    }

    public void setStagesSansEncadrant(long stagesSansEncadrant) {
        this.stagesSansEncadrant = stagesSansEncadrant;
    }

    public long getAvancementMoyen() {
        return avancementMoyen;
    }

    public void setAvancementMoyen(long avancementMoyen) {
        this.avancementMoyen = avancementMoyen;
    }

    public long getEtapesValidees() {
        return etapesValidees;
    }

    public void setEtapesValidees(long etapesValidees) {
        this.etapesValidees = etapesValidees;
    }

    public long getEtapesTotal() {
        return etapesTotal;
    }

    public void setEtapesTotal(long etapesTotal) {
        this.etapesTotal = etapesTotal;
    }

    public Map<String, Long> getStagesParStatut() {
        return stagesParStatut;
    }

    public void setStagesParStatut(Map<String, Long> stagesParStatut) {
        this.stagesParStatut = stagesParStatut;
    }

    public Map<String, Long> getStagesParEntreprise() {
        return stagesParEntreprise;
    }

    public void setStagesParEntreprise(Map<String, Long> stagesParEntreprise) {
        this.stagesParEntreprise = stagesParEntreprise;
    }

    public Map<String, Long> getStagesParFiliere() {
        return stagesParFiliere;
    }

    public void setStagesParFiliere(Map<String, Long> stagesParFiliere) {
        this.stagesParFiliere = stagesParFiliere;
    }
}
