package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.BuscarColaboradoresViaFiltrosUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;

public class BuscarColaboradesViaFiltroUseCaseImpl
        implements BuscarColaboradoresViaFiltrosUseCase {

    private final ColaboradorGateway colaboradorGateway;

    public BuscarColaboradesViaFiltroUseCaseImpl(
            final ColaboradorGateway colaboradorGateway
    ) {
        this.colaboradorGateway = colaboradorGateway;
    }

    @Override
    public Paginado<Colaborador> buscar(RequisicaoFiltroColaborador requisicao) {
        if (requisicao.pagina() < 0) {
            throw new RequisicaoInvalidaException("A página não pode ser negativa");
        }
        if (requisicao.tamanho() <= 0) {
            throw new RequisicaoInvalidaException("O tamanho da página deve ser maior que zero");
        }
        return this.colaboradorGateway.buscarPorFiltros(requisicao);
    }
}
