package br.com.devsombrero.dfponto.srv.trabalhador.application.port.output;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
