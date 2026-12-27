package com.isil.conference.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurResponseDto> handleNotFound(ResourceNotFoundException ex) {
        return construireReponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(RegleMetierException.class)
    public ResponseEntity<ErreurResponseDto> handleRegleMetier(RegleMetierException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(AccesRefuseException.class)
    public ResponseEntity<ErreurResponseDto> handleAccesRefuse(AccesRefuseException ex) {
        return construireReponse(HttpStatus.FORBIDDEN, ex.getMessage(), null);
    }

    @ExceptionHandler(ConflitMetierException.class)
    public ResponseEntity<ErreurResponseDto> handleConflit(ConflitMetierException ex) {
        return construireReponse(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurResponseDto> handleValidation(MethodArgumentNotValidException ex) {
        List<String> details = new ArrayList<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            details.add(fieldError.getField() + " : " + fieldError.getDefaultMessage());
        }
        return construireReponse(HttpStatus.BAD_REQUEST, "Données invalides", details);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErreurResponseDto> handleMissingParam(MissingServletRequestParameterException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Paramètre obligatoire manquant : " + ex.getParameterName(), null);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErreurResponseDto> handleMissingPart(MissingServletRequestPartException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Partie multipart obligatoire manquante : " + ex.getRequestPartName(), null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurResponseDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Format invalide pour le paramètre : " + ex.getName(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurResponseDto> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Corps de requête JSON invalide ou valeur d'énumération incorrecte", null);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErreurResponseDto> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, "Le fichier PDF dépasse la taille maximale autorisée (10 Mo)", null);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurResponseDto> handleIllegalArgument(IllegalArgumentException ex) {
        return construireReponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurResponseDto> handleGenericException(Exception ex) {
        return construireReponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur : " + ex.getMessage(), null);
    }

    private ResponseEntity<ErreurResponseDto> construireReponse(HttpStatus status, String message, List<String> details) {
        ErreurResponseDto response = new ErreurResponseDto(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                details
        );
        return ResponseEntity.status(status).body(response);
    }
}
