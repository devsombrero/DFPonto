package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception;

public class EntidadeUnprocessableException extends RuntimeException {
    public EntidadeUnprocessableException(String message) {
        super(message);
    }
}
