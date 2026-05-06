package pl.inpost.gateway.api;

import jakarta.validation.ConstraintViolationException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.inpost.gateway.infrastructure.inpost.InvalidUpstreamRequestException;
import pl.inpost.gateway.infrastructure.inpost.UpstreamServiceException;

@RestControllerAdvice
class RestExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail handleConstraintViolation(ConstraintViolationException exception) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid request parameters");
        problem.setDetail(exception.getMessage());
        return problem;
    }

    @ExceptionHandler(UpstreamServiceException.class)
    ProblemDetail handleUpstreamServiceException(UpstreamServiceException exception) {
        LOG.error("InPost upstream request failed", exception);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY);
        problem.setTitle("InPost API request failed");
        problem.setDetail(exception.getMessage());
        return problem;
    }

    @ExceptionHandler(InvalidUpstreamRequestException.class)
    ProblemDetail handleInvalidUpstreamRequest(InvalidUpstreamRequestException exception) {
        LOG.error("InPost upstream rejected a gateway request", exception);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY);
        problem.setTitle("InPost API rejected gateway request");
        problem.setDetail(exception.getMessage());
        return problem;
    }

    @ExceptionHandler(CallNotPermittedException.class)
    ProblemDetail handleOpenCircuitBreaker(CallNotPermittedException exception) {
        LOG.warn("Circuit breaker is open for InPost points API", exception);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);
        problem.setTitle("InPost API is temporarily unavailable");
        problem.setDetail("Circuit breaker is open for InPost points API");
        return problem;
    }
}
