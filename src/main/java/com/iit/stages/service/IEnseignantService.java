package com.iit.stages.service;

import com.iit.stages.model.Enseignant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Gestion des enseignants par l'administrateur.
 */
public interface IEnseignantService {

    Page<Enseignant> rechercher(String motCle, Pageable pageable);

    List<Enseignant> listerTous();

    Enseignant trouverParId(Long id);

    Enseignant creer(Enseignant enseignant);

    Enseignant modifier(Long id, Enseignant donnees);

    void supprimer(Long id);
}
