package br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
