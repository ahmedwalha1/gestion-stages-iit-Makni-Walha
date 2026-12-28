package com.iit.stages.exception;

/**
 * Exception métier levée lorsqu'une règle fonctionnelle n'est pas respectée
 * (ex. date de fin avant la date de début, étudiant qui a déjà un stage en cours — HTTP 400).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
