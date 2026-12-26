package br.com.devsombrero.dfponto.srv.afastamento.domain.exception;

public class EntidadeUnprocessableException extends RuntimeException {
    public EntidadeUnprocessableException(String message) {
        super(message);
    }
}
