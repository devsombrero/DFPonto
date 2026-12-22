package br.com.devsombrero.dfponto.srv.marcacao.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.marcacao.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
