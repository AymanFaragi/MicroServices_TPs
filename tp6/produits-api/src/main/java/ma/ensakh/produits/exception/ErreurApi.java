package ma.ensakh.produits.exception;

import org.springframework.http.HttpStatus;

import java.time.Instant;

/** Corps JSON commun à toutes les erreurs de l'API. */
public record ErreurApi(Instant timestamp, int status, String error, String message) {

    public static ErreurApi of(HttpStatus status, String message) {
        return new ErreurApi(Instant.now(), status.value(), status.getReasonPhrase(), message);
    }
}
