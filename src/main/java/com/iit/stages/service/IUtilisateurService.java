package com.iit.stages.service;

import com.iit.stages.model.Utilisateur;

/**
 * Accès au compte connecté, quel que soit son rôle.
 */
public interface IUtilisateurService {

    Utilisateur trouverParEmail(String email);
}
