package com.iit.stages.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Erreurs des pages SSR. Les erreurs métier prévisibles sont traitées par les contrôleurs
 * (message affiché dans la page) ; ici arrivent les accès interdits, introuvables ou imprévus.
 */
@ControllerAdvice(basePackages = "com.iit.stages.controller.mvc")
public class GlobalMvcExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalMvcExceptionHandler.class);

    @ExceptionHandler({ResourceNotFoundException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable() {
        return "error/404";
    }

    @ExceptionHandler({UnauthorizedActionException.class, AccessDeniedException.class})
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String interdit(RuntimeException ex, Model model) {
        if (ex instanceof UnauthorizedActionException) {
            model.addAttribute("messageErreur", ex.getMessage());
        }
        return "error/403";
    }

    /** Le détail technique va dans les journaux, jamais dans la page. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String imprevu(Exception ex) {
        LOGGER.error("Erreur imprévue dans une page SSR", ex);
        return "error/500";
    }
}
