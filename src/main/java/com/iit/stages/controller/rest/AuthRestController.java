package com.iit.stages.controller.rest;

import com.iit.stages.dto.AuthRequestDTO;
import com.iit.stages.dto.AuthResponseDTO;
import com.iit.stages.dto.UserInfoDTO;
import com.iit.stages.dto.mapper.UtilisateurMapper;
import com.iit.stages.security.JwtUtil;
import com.iit.stages.service.IUtilisateurService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Connexion de l'interface CSR : un email et un mot de passe valides donnent un jeton JWT.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final IUtilisateurService utilisateurService;

    public AuthRestController(AuthenticationManager authenticationManager,
                              JwtUtil jwtUtil,
                              IUtilisateurService utilisateurService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.utilisateurService = utilisateurService;
    }

    @PostMapping("/login")
    public AuthResponseDTO connecter(@Valid @RequestBody AuthRequestDTO requete) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(requete.getEmail(), requete.getMotDePasse()));
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        UserInfoDTO compte = UtilisateurMapper.toUserInfo(
                utilisateurService.trouverParEmail(userDetails.getUsername()));
        return new AuthResponseDTO(jwtUtil.generateToken(userDetails), jwtUtil.getExpirationMs(), compte);
    }

    @GetMapping("/me")
    public UserInfoDTO compteConnecte(Principal principal) {
        return UtilisateurMapper.toUserInfo(utilisateurService.trouverParEmail(principal.getName()));
    }
}
