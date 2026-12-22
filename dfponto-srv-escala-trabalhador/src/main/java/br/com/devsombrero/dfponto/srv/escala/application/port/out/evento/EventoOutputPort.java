package br.com.devsombrero.dfponto.srv.escala.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.escala.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
