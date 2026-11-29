package tn.esprit.autoloc.control;

import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = {VehiculeRestController.class, TarificationRestController.class})
public class VehiculeExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail donneesInvalides(IllegalArgumentException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ProblemDetail vehiculeIntrouvable(NoSuchElementException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Vehicule introuvable");
    }
}
