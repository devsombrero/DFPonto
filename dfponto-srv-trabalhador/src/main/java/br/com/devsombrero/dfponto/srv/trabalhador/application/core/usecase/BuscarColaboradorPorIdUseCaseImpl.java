package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.BuscarColaboradorPorIdUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;

public class BuscarColaboradorPorIdUseCaseImpl implements BuscarColaboradorPorIdUseCase {

    private final ColaboradorGateway colaboradorGateway;

    public BuscarColaboradorPorIdUseCaseImpl(final ColaboradorGateway colaboradorGateway) {
        this.colaboradorGateway = colaboradorGateway;
    }

    @Override
    public RetornoColaborador buscarPorId(final String id) {
        return colaboradorGateway.buscarPorId(id)
                .map(RetornoColaboradorMapper::toResponse)
                .orElseThrow(() -> new EntidadeNotFoundException("Colaborador não encontrado: " + id));
    }
}
