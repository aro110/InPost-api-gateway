package pl.inpost.gateway.api;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.inpost.gateway.infrastructure.inpost.UpstreamServiceException;

@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid request parameters");
        problem.setDetail(exception.getMessage());
        return problem;
    }

    @ExceptionHandler(UpstreamServiceException.class)
    ProblemDetail handleUpstreamServiceException(UpstreamServiceException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY);
        problem.setTitle("InPost API request failed");
        problem.setDetail(exception.getMessage());
        return problem;
    }
}
