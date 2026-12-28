package com.iit.stages.dto.mapper;

import com.iit.stages.dto.EnseignantRequestDTO;
import com.iit.stages.dto.EnseignantResponseDTO;
import com.iit.stages.dto.EtudiantRequestDTO;
import com.iit.stages.dto.EtudiantResponseDTO;
import com.iit.stages.dto.UserInfoDTO;
import com.iit.stages.model.Enseignant;
import com.iit.stages.model.Etudiant;
import com.iit.stages.model.Role;
import com.iit.stages.model.Utilisateur;
import java.util.ArrayList;
import java.util.List;

/**
 * Mapper statique simple pour convertir les entités Étudiant et Enseignant vers/depuis leurs DTOs.
 */
public final class UtilisateurMapper {

    private UtilisateurMapper() {
    }

    public static Etudiant toEtudiantEntity(EtudiantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Etudiant etudiant = new Etudiant();
        etudiant.setNom(dto.getNom());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setMotDePasse(dto.getMotDePasse());
        etudiant.setTelephone(dto.getTelephone());
        etudiant.setNumeroCarte(dto.getNumeroCarte());
        etudiant.setFiliere(dto.getFiliere());
        etudiant.setNiveau(dto.getNiveau());
        etudiant.setPromotion(dto.getPromotion());
        etudiant.setActif(dto.isActif());
        return etudiant;
    }

    public static EtudiantResponseDTO toEtudiantDTO(Etudiant entity) {
        if (entity == null) {
            return null;
        }
        EtudiantResponseDTO dto = new EtudiantResponseDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());
        dto.setActif(entity.isActif());
        dto.setNumeroCarte(entity.getNumeroCarte());
        dto.setFiliere(entity.getFiliere());
        dto.setNiveau(entity.getNiveau());
        dto.setPromotion(entity.getPromotion());
        return dto;
    }

    public static Enseignant toEnseignantEntity(EnseignantRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        Enseignant enseignant = new Enseignant();
        enseignant.setNom(dto.getNom());
        enseignant.setPrenom(dto.getPrenom());
        enseignant.setEmail(dto.getEmail());
        enseignant.setMotDePasse(dto.getMotDePasse());
        enseignant.setTelephone(dto.getTelephone());
        enseignant.setMatricule(dto.getMatricule());
        enseignant.setSpecialite(dto.getSpecialite());
        enseignant.setGrade(dto.getGrade());
        enseignant.setActif(dto.isActif());
        return enseignant;
    }

    public static EnseignantResponseDTO toEnseignantDTO(Enseignant entity) {
        if (entity == null) {
            return null;
        }
        EnseignantResponseDTO dto = new EnseignantResponseDTO();
        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());
        dto.setActif(entity.isActif());
        dto.setMatricule(entity.getMatricule());
        dto.setSpecialite(entity.getSpecialite());
        dto.setGrade(entity.getGrade());
        return dto;
    }

    /** Pré-remplit le formulaire de modification (le mot de passe n'est jamais renvoyé). */
    public static EtudiantRequestDTO toRequestDTO(Etudiant etudiant) {
        EtudiantRequestDTO dto = new EtudiantRequestDTO();
        dto.setNom(etudiant.getNom());
        dto.setPrenom(etudiant.getPrenom());
        dto.setEmail(etudiant.getEmail());
        dto.setTelephone(etudiant.getTelephone());
        dto.setNumeroCarte(etudiant.getNumeroCarte());
        dto.setFiliere(etudiant.getFiliere());
        dto.setNiveau(etudiant.getNiveau());
        dto.setPromotion(etudiant.getPromotion());
        dto.setActif(etudiant.isActif());
        return dto;
    }

    /** Pré-remplit le formulaire de modification (le mot de passe n'est jamais renvoyé). */
    public static EnseignantRequestDTO toRequestDTO(Enseignant enseignant) {
        EnseignantRequestDTO dto = new EnseignantRequestDTO();
        dto.setNom(enseignant.getNom());
        dto.setPrenom(enseignant.getPrenom());
        dto.setEmail(enseignant.getEmail());
        dto.setTelephone(enseignant.getTelephone());
        dto.setMatricule(enseignant.getMatricule());
        dto.setSpecialite(enseignant.getSpecialite());
        dto.setGrade(enseignant.getGrade());
        dto.setActif(enseignant.isActif());
        return dto;
    }

    public static UserInfoDTO toUserInfo(Utilisateur utilisateur) {
        List<String> roles = new ArrayList<>();
        for (Role role : utilisateur.getRoles()) {
            roles.add(role.getRole());
        }
        return new UserInfoDTO(utilisateur.getId(), utilisateur.getNom(), utilisateur.getPrenom(),
                utilisateur.getEmail(), roles);
    }
}
