package br.com.devsombrero.dfponto.srv.empresa.domain.exception;

public class EntidadeUnprocessableException extends RuntimeException {
    public EntidadeUnprocessableException(String message) {
        super(message);
    }
}
