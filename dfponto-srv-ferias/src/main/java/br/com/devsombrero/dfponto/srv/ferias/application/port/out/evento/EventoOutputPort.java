package br.com.devsombrero.dfponto.srv.ferias.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.ferias.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
