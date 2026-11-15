package ma.ensakh.produits.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.stream.Collectors;


@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger log = LoggerFactory.getLogger(GestionnaireErreurs.class);

    /** 404 : produit introuvable. */
    @ExceptionHandler(ProduitIntrouvableException.class)
    public ResponseEntity<ErreurApi> introuvable(ProduitIntrouvableException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** 400 : données invalides (@Valid). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> invalide(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        return reponse(HttpStatus.BAD_REQUEST, "Données invalides - " + message);
    }

    /** 400 : JSON mal formé ou de mauvais type. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> jsonIllisible(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "JSON mal formé ou illisible");
    }

    /** 400 : identifiant non numérique dans l'URI (/produits/abc). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurApi> typeInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Paramètre invalide : " + e.getName());
    }

    /** 415 : corps envoyé avec un autre type que application/json. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErreurApi> typeNonSupporte(HttpMediaTypeNotSupportedException e) {
        return reponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Le corps doit être en application/json");
    }

    /** 404 : URL qui ne correspond à aucun endpoint. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErreurApi> ressourceInconnue(NoResourceFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, "Ressource inconnue : /" + e.getResourcePath());
    }

    /** 500 : toute autre erreur, sans détail technique pour le client. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErreurApi> interne(Exception e) {
        log.error("Erreur interne", e);
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Une erreur interne est survenue");
    }

    private static ResponseEntity<ErreurApi> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(ErreurApi.of(status, message));
    }
}
