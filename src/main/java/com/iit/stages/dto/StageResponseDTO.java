package com.iit.stages.dto;

import com.iit.stages.model.enums.StatutStage;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Stage renvoyé par l'API REST (les entités JPA ne sont jamais exposées).
 */
public class StageResponseDTO {

    private Long id;
    private String titre;
    private String description;
    private String technologies;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private StatutStage statut;

    private int avancementDeclare;
    private String commentaireAvancement;
    private LocalDateTime dateAvancement;

    private int etapesValidees;
    private int etapesTotal;

    private Long etudiantId;
    private String etudiantNomComplet;
    private String etudiantEmail;
    private String etudiantFiliere;

    private Long enseignantId;
    private String enseignantNomComplet;
    private String enseignantEmail;

    private Long entrepriseId;
    private String entrepriseNom;
    private String entrepriseVille;
    private String tuteurEntreprise;

    public StageResponseDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTechnologies() {
        return technologies;
    }

    public void setTechnologies(String technologies) {
        this.technologies = technologies;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public void setStatut(StatutStage statut) {
        this.statut = statut;
    }

    public int getAvancementDeclare() {
        return avancementDeclare;
    }

    public void setAvancementDeclare(int avancementDeclare) {
        this.avancementDeclare = avancementDeclare;
    }

    public String getCommentaireAvancement() {
        return commentaireAvancement;
    }

    public void setCommentaireAvancement(String commentaireAvancement) {
        this.commentaireAvancement = commentaireAvancement;
    }

    public LocalDateTime getDateAvancement() {
        return dateAvancement;
    }

    public void setDateAvancement(LocalDateTime dateAvancement) {
        this.dateAvancement = dateAvancement;
    }

    public int getEtapesValidees() {
        return etapesValidees;
    }

    public void setEtapesValidees(int etapesValidees) {
        this.etapesValidees = etapesValidees;
    }

    public int getEtapesTotal() {
        return etapesTotal;
    }

    public void setEtapesTotal(int etapesTotal) {
        this.etapesTotal = etapesTotal;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public void setEtudiantId(Long etudiantId) {
        this.etudiantId = etudiantId;
    }

    public String getEtudiantNomComplet() {
        return etudiantNomComplet;
    }

    public void setEtudiantNomComplet(String etudiantNomComplet) {
        this.etudiantNomComplet = etudiantNomComplet;
    }

    public String getEtudiantEmail() {
        return etudiantEmail;
    }

    public void setEtudiantEmail(String etudiantEmail) {
        this.etudiantEmail = etudiantEmail;
    }

    public String getEtudiantFiliere() {
        return etudiantFiliere;
    }

    public void setEtudiantFiliere(String etudiantFiliere) {
        this.etudiantFiliere = etudiantFiliere;
    }

    public Long getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(Long enseignantId) {
        this.enseignantId = enseignantId;
    }

    public String getEnseignantNomComplet() {
        return enseignantNomComplet;
    }

    public void setEnseignantNomComplet(String enseignantNomComplet) {
        this.enseignantNomComplet = enseignantNomComplet;
    }

    public String getEnseignantEmail() {
        return enseignantEmail;
    }

    public void setEnseignantEmail(String enseignantEmail) {
        this.enseignantEmail = enseignantEmail;
    }

    public Long getEntrepriseId() {
        return entrepriseId;
    }

    public void setEntrepriseId(Long entrepriseId) {
        this.entrepriseId = entrepriseId;
    }

    public String getEntrepriseNom() {
        return entrepriseNom;
    }

    public void setEntrepriseNom(String entrepriseNom) {
        this.entrepriseNom = entrepriseNom;
    }

    public String getEntrepriseVille() {
        return entrepriseVille;
    }

    public void setEntrepriseVille(String entrepriseVille) {
        this.entrepriseVille = entrepriseVille;
    }

    public String getTuteurEntreprise() {
        return tuteurEntreprise;
    }

    public void setTuteurEntreprise(String tuteurEntreprise) {
        this.tuteurEntreprise = tuteurEntreprise;
    }
}
