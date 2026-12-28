package com.iit.stages.service;

import com.iit.stages.model.Entreprise;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Gestion des entreprises par l'administrateur.
 */
public interface IEntrepriseService {

    Page<Entreprise> rechercher(String motCle, Pageable pageable);

    List<Entreprise> listerToutes();

    Entreprise trouverParId(Long id);

    Entreprise creer(Entreprise entreprise);

    Entreprise modifier(Long id, Entreprise donnees);

    void supprimer(Long id);
}
