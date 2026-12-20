package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception;

public class RequisicaoInvalidaException extends RuntimeException {
    public RequisicaoInvalidaException(String message) {
        super(message);
    }
}
