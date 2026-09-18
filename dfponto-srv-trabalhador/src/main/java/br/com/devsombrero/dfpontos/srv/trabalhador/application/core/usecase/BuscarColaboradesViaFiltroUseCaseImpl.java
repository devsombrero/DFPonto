package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFiltroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.BuscarColaboradoresViaFiltrosUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;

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
        return this.colaboradorGateway.buscarPorFiltros(requisicao);
    }
}
