package com.iit.stages.model;

import com.iit.stages.model.enums.StatutEtape;
import com.iit.stages.model.enums.StatutStage;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stage d'un étudiant dans une entreprise d'accueil, suivi par un enseignant encadrant.
 *
 * Deux mesures distinctes cohabitent volontairement :
 * - l'avancement déclaré par l'étudiant (un pourcentage) ;
 * - les étapes validées par l'enseignant.
 * L'une n'écrase jamais l'autre.
 */
@Entity
@Table(name = "stages")
public class Stage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre du stage est obligatoire")
    @Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères")
    @Column(nullable = false, length = 150)
    private String titre;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    @Column(length = 2000)
    private String description;

    @Size(max = 300, message = "La liste des technologies ne doit pas dépasser 300 caractères")
    @Column(length = 300)
    private String technologies;

    @NotNull(message = "La date de début est obligatoire")
    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutStage statut = StatutStage.EN_ATTENTE;

    @Min(value = 0, message = "L'avancement ne peut pas être négatif")
    @Max(value = 100, message = "L'avancement ne peut pas dépasser 100 %")
    @Column(name = "avancement_declare", nullable = false)
    private int avancementDeclare = 0;

    @Size(max = 1500, message = "Le commentaire ne doit pas dépasser 1500 caractères")
    @Column(name = "commentaire_avancement", length = 1500)
    private String commentaireAvancement;

    @Column(name = "date_avancement")
    private LocalDateTime dateAvancement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entreprise_id", nullable = false)
    private Entreprise entreprise;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<EtapeProgression> etapes = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReunionSuivi> reunions = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Observation> observations = new ArrayList<>();

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Livrable> livrables = new ArrayList<>();

    public Stage() {
    }

    public Stage(String titre, String description, String technologies,
                 LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Entreprise entreprise) {
        this.titre = titre;
        this.description = description;
        this.technologies = technologies;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    /** Ajoute une étape en maintenant les deux côtés de la relation. */
    public void ajouterEtape(EtapeProgression etape) {
        etapes.add(etape);
        etape.setStage(this);
    }

    public int getNombreEtapesValidees() {
        int total = 0;
        for (EtapeProgression etape : etapes) {
            if (etape.getStatut() == StatutEtape.VALIDEE) {
                total++;
            }
        }
        return total;
    }

    /** Première étape qui n'est pas encore validée, ou null si tout est validé. */
    public EtapeProgression getProchaineEtape() {
        for (EtapeProgression etape : etapes) {
            if (etape.getStatut() != StatutEtape.VALIDEE) {
                return etape;
            }
        }
        return null;
    }

    /**
     * Règle unique du cycle de vie : en attente sans encadrant, terminé quand toutes
     * les étapes sont validées, en cours dans les autres cas.
     */
    public void actualiserStatut() {
        if (enseignant == null) {
            statut = StatutStage.EN_ATTENTE;
        } else if (!etapes.isEmpty() && getNombreEtapesValidees() == etapes.size()) {
            statut = StatutStage.TERMINE;
        } else {
            statut = StatutStage.EN_COURS;
        }
    }

    public boolean estEncadrePar(String email) {
        return enseignant != null && enseignant.getEmail().equalsIgnoreCase(email);
    }

    public boolean appartientA(String email) {
        return etudiant != null && etudiant.getEmail().equalsIgnoreCase(email);
    }

    /** L'administrateur voit tous les stages, les autres uniquement ceux qui les concernent. */
    public boolean estAccessiblePar(Utilisateur utilisateur) {
        return utilisateur instanceof Administrateur
                || estEncadrePar(utilisateur.getEmail())
                || appartientA(utilisateur.getEmail());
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

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public void setEtudiant(Etudiant etudiant) {
        this.etudiant = etudiant;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }

    public void setEntreprise(Entreprise entreprise) {
        this.entreprise = entreprise;
    }

    public List<EtapeProgression> getEtapes() {
        return etapes;
    }

    public void setEtapes(List<EtapeProgression> etapes) {
        this.etapes = etapes;
    }

    public List<ReunionSuivi> getReunions() {
        return reunions;
    }

    public void setReunions(List<ReunionSuivi> reunions) {
        this.reunions = reunions;
    }

    public List<Observation> getObservations() {
        return observations;
    }

    public void setObservations(List<Observation> observations) {
        this.observations = observations;
    }

    public List<Livrable> getLivrables() {
        return livrables;
    }

    public void setLivrables(List<Livrable> livrables) {
        this.livrables = livrables;
    }

    @Override
    public String toString() {
        return "Stage{id=" + id + ", titre='" + titre + "', statut=" + statut + '}';
    }
}
