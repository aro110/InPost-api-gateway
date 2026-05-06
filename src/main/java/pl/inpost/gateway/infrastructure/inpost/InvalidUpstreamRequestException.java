package pl.inpost.gateway.infrastructure.inpost;

public class InvalidUpstreamRequestException extends RuntimeException {

    public InvalidUpstreamRequestException(String message) {
        super(message);
    }
}
