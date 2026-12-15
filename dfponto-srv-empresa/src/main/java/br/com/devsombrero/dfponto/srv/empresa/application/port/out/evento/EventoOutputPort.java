package br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
