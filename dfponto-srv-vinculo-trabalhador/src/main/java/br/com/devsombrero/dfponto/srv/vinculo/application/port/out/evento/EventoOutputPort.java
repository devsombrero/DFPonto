package br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
