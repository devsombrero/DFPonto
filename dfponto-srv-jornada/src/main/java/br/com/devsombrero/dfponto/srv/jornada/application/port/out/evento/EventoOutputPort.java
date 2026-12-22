package br.com.devsombrero.dfponto.srv.jornada.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.jornada.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
