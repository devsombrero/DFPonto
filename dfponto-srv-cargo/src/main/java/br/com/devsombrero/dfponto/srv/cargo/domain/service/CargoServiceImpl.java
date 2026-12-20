package br.com.devsombrero.dfponto.srv.cargo.domain.service;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.ApagarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.AtualizarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.BuscarCargoPaginadoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.CadastrarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CargoServiceImpl implements CargoService {

    private final CadastrarCargoInputPort cadastrarCargoInputPort;
    private final BuscarCargoInputPort buscarCargoInputPort;
    private final BuscarCargoPaginadoInputPort buscarCargoPaginadoInputPort;
    private final AtualizarCargoInputPort atualizarCargoInputPort;
    private final ApagarCargoInputPort apagarCargoInputPort;

    @Override
    public Paginado<RetornoCargo> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusCargo status) {
        return buscarCargoPaginadoInputPort.buscarPaginado(tamanhoPagina, paginaAtual, status);
    }

    @Override
    public RetornoCargo cadastrar(Cargo cargo) {
        return cadastrarCargoInputPort.cadastrar(cargo);
    }

    @Override
    public RetornoCargo buscarPorId(String id) {
        return buscarCargoInputPort.buscarPorId(id);
    }

    @Override
    public RetornoCargo atualizar(String id, Cargo cargo) {
        return atualizarCargoInputPort.atualizar(id, cargo);
    }

    @Override
    public void apagar(String id) {
        apagarCargoInputPort.apagar(id);
    }
}
