package br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MarcacaoPersistenceOutputPort {

    Optional<Marcacao> buscarPorId(String id);

    Paginado<Marcacao> buscarPorPeriodo(
            String vinculoId,
            LocalDateTime inicio,
            LocalDateTime fim,
            int tamanhoPagina,
            int paginaAtual
    );

    long ultimoNsr(String vinculoId);

    boolean existeValidaNoMinuto(String vinculoId, LocalDateTime dataHora);

    Marcacao salvar(Marcacao marcacao);

    Marcacao desconsiderar(String id, Marcacao marcacao);
}
