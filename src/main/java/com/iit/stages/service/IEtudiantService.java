package com.iit.stages.service;

import com.iit.stages.model.Etudiant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Gestion des étudiants par l'administrateur.
 */
public interface IEtudiantService {

    Page<Etudiant> rechercher(String motCle, Pageable pageable);

    List<Etudiant> listerTous();

    Etudiant trouverParId(Long id);

    Etudiant creer(Etudiant etudiant);

    Etudiant modifier(Long id, Etudiant donnees);

    void supprimer(Long id);
}
