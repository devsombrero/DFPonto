package br.com.devsombrero.dfponto.srv.apuracao.application.port.out.evento;

import br.com.devsombrero.dfponto.srv.apuracao.domain.event.Evento;

public interface EventoOutputPort {
    void publicar(Evento<?> evento);
}
