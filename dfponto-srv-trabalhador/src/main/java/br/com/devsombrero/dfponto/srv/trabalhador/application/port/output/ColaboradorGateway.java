package br.com.devsombrero.dfponto.srv.trabalhador.application.port.output;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;

import java.util.Optional;

public interface ColaboradorGateway {
    Paginado<Colaborador> buscarPorFiltros(RequisicaoFiltroColaborador filtroColaborador);
    Colaborador salvar(Colaborador colaborador);
    Colaborador atualizar(Colaborador colaborador);
    Optional<Colaborador> buscarPorId(String id);
    void removerPorId(String id);
    boolean existePorCpf(String cpf);
    boolean existePorCpfEIdDiferente(String cpf, String id);
}
