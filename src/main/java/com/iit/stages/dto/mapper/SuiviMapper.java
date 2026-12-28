package com.iit.stages.dto.mapper;

import com.iit.stages.dto.EtapeProgressionDTO;
import com.iit.stages.dto.LivrableDTO;
import com.iit.stages.dto.ObservationDTO;
import com.iit.stages.dto.ReunionSuiviDTO;
import com.iit.stages.model.EtapeProgression;
import com.iit.stages.model.Livrable;
import com.iit.stages.model.Observation;
import com.iit.stages.model.ReunionSuivi;

/**
 * Conversion des éléments de suivi (étapes, réunions, observations, livrables).
 * Les identifiants, dates et auteurs envoyés par un client ne sont jamais recopiés
 * dans l'entité : ils sont fixés par le service.
 */
public final class SuiviMapper {

    private SuiviMapper() {
    }

    public static EtapeProgressionDTO toEtapeDTO(EtapeProgression etape) {
        EtapeProgressionDTO dto = new EtapeProgressionDTO();
        dto.setId(etape.getId());
        dto.setOrdre(etape.getOrdre());
        dto.setTitre(etape.getTitre());
        dto.setDescription(etape.getDescription());
        dto.setDateEcheance(etape.getDateEcheance());
        dto.setDateValidation(etape.getDateValidation());
        dto.setStatut(etape.getStatut());
        dto.setCommentaireValidation(etape.getCommentaireValidation());
        dto.setStageId(etape.getStage().getId());
        return dto;
    }

    public static ReunionSuivi toReunionEntity(ReunionSuiviDTO dto) {
        ReunionSuivi reunion = new ReunionSuivi();
        reunion.setDateReunion(dto.getDateReunion());
        reunion.setSujet(dto.getSujet());
        reunion.setLieuOuLien(dto.getLieuOuLien());
        reunion.setCompteRendu(dto.getCompteRendu());
        reunion.setStatut(dto.getStatut());
        return reunion;
    }

    public static ReunionSuiviDTO toReunionDTO(ReunionSuivi reunion) {
        ReunionSuiviDTO dto = new ReunionSuiviDTO();
        dto.setId(reunion.getId());
        dto.setDateReunion(reunion.getDateReunion());
        dto.setSujet(reunion.getSujet());
        dto.setLieuOuLien(reunion.getLieuOuLien());
        dto.setCompteRendu(reunion.getCompteRendu());
        dto.setStatut(reunion.getStatut());
        dto.setStageId(reunion.getStage().getId());
        dto.setStageTitre(reunion.getStage().getTitre());
        dto.setEtudiantNomComplet(reunion.getStage().getEtudiant().getNomComplet());
        return dto;
    }

    public static Observation toObservationEntity(ObservationDTO dto) {
        return new Observation(dto.getType(), dto.getContenu());
    }

    public static ObservationDTO toObservationDTO(Observation observation) {
        ObservationDTO dto = new ObservationDTO();
        dto.setId(observation.getId());
        dto.setType(observation.getType());
        dto.setContenu(observation.getContenu());
        dto.setDateCreation(observation.getDateCreation());
        dto.setStageId(observation.getStage().getId());
        dto.setAuteurNomComplet(observation.getAuteur().getNomComplet());
        return dto;
    }

    public static Livrable toLivrableEntity(LivrableDTO dto) {
        return new Livrable(dto.getTitre(), dto.getType(), dto.getDescription(), dto.getUrlLien());
    }

    public static LivrableDTO toLivrableDTO(Livrable livrable) {
        LivrableDTO dto = new LivrableDTO();
        dto.setId(livrable.getId());
        dto.setTitre(livrable.getTitre());
        dto.setType(livrable.getType());
        dto.setDescription(livrable.getDescription());
        dto.setUrlLien(livrable.getUrlLien());
        dto.setDateDepot(livrable.getDateDepot());
        dto.setStageId(livrable.getStage().getId());
        return dto;
    }
}
