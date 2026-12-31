package com.commind.commind.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforme les erreurs de tous les contrôleurs en réponses JSON claires.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    // Données invalides (@Valid) -> 400, un message par champ
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gererErreursValidation(MethodArgumentNotValidException exception) {

        Map<String, String> erreurs = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(erreur ->
                erreurs.put(erreur.getField(), erreur.getDefaultMessage())
        );

        return erreurs;
    }

    // Règle de gestion non respectée -> 400, un message
    @ExceptionHandler(RegleMetierException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gererRegleMetier(RegleMetierException exception) {
        return Map.of("erreur", exception.getMessage());
    }

    // JSON mal formé ou valeur inconnue (ex. mode de paiement mal écrit) -> 400
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gererJsonIllisible(HttpMessageNotReadableException exception) {
        return Map.of("erreur", "Données illisibles : vérifiez le format JSON et les valeurs "
                + "(modes de paiement possibles : ESPECES, ORANGE_MONEY, MOOV_MONEY, VIREMENT, AUTRE)");
    }

    // Paramètre d'URL mal écrit (ex. ?du=31-12-2026 ou ?statut=payee) -> 400
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> gererParametreInvalide(MethodArgumentTypeMismatchException exception) {
        return Map.of("erreur", "Paramètre « " + exception.getName() + " » invalide : dates au format AAAA-MM-JJ, "
                + "statut parmi NON_PAYEE, PARTIELLE, PAYEE");
    }
}
