package br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
