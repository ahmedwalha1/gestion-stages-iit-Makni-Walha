package com.iit.stages.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Enseignant encadrant assurant le suivi académique des stagiaires affectés.
 */
@Entity
@Table(name = "enseignants")
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Le matricule enseignant est obligatoire")
    @Size(max = 40, message = "Le matricule ne doit pas dépasser 40 caractères")
    @Column(nullable = false, unique = true, length = 40)
    private String matricule;

    @Size(max = 100, message = "La spécialité ne doit pas dépasser 100 caractères")
    @Column(length = 100)
    private String specialite;

    @Size(max = 60, message = "Le grade ne doit pas dépasser 60 caractères")
    @Column(length = 60)
    private String grade;

    @OneToMany(mappedBy = "enseignant", fetch = FetchType.LAZY)
    private List<Stage> stagesEncadres = new ArrayList<>();

    public Enseignant() {
    }

    public Enseignant(String nom, String prenom, String email, String motDePasse, String telephone,
                      String matricule, String specialite, String grade) {
        super(nom, prenom, email, motDePasse, telephone);
        this.matricule = matricule;
        this.specialite = specialite;
        this.grade = grade;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public List<Stage> getStagesEncadres() {
        return stagesEncadres;
    }

    public void setStagesEncadres(List<Stage> stagesEncadres) {
        this.stagesEncadres = stagesEncadres;
    }

    @Override
    public String toString() {
        return "Enseignant{id=" + getId()
                + ", matricule='" + matricule + '\''
                + ", specialite='" + specialite + "'}";
    }
}
