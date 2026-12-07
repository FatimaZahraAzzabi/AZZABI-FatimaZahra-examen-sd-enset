package ma.enset.transfer.commands;

import org.axonframework.commandhandling.CommandExecutionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class CommandExceptionHandler {

    /** Règle métier refusée par l'agrégat (montant, solde, transition) : 422 plutôt que 500. */
    @ExceptionHandler(CommandExecutionException.class)
    ProblemDetail businessRuleRejected(CommandExecutionException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }
}
