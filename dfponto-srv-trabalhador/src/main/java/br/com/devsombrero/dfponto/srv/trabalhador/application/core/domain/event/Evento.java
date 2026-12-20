package br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event;

import java.time.LocalDateTime;

public record Evento<T>(
        String tipo,
        String id,
        LocalDateTime ocorridoEm,
        T dados
) {

    public static <T> Evento<T> de(String tipo, String id, T dados) {
        return new Evento<>(tipo, id, LocalDateTime.now(), dados);
    }
}
