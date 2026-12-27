package br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
