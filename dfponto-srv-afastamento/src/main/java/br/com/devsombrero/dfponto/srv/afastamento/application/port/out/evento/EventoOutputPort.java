package br.com.devsombrero.dfponto.srv.afastamento.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.afastamento.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
