package br.com.devsombrero.dfponto.srv.cargo.adapter.in.rest.cargo;

import br.com.devsombrero.dfponto.srv.cargo.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.cargo.adapter.in.dto.RequisicaoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.cargo.domain.service.CargoService;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cargos")
@RequiredArgsConstructor
public class CargoController implements SwaggerCargoController {

    private final CargoService cargoService;

    @Override
    public Paginado<RetornoCargo> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusCargo status) {
        return cargoService.buscarPaginado(tamanhoPagina, paginaAtual, status);
    }

    @Override
    public RetornoCargo cadastrar(@Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoCargo requisicaoCargo) {
        return cargoService.cadastrar(requisicaoCargo.toDomain());
    }

    @Override
    public RetornoCargo buscarPorId(@PathVariable String id) {
        return cargoService.buscarPorId(id);
    }

    @Override
    public RetornoCargo atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoCargo requisicaoCargo
    ) {
        return cargoService.atualizar(id, requisicaoCargo.toDomain());
    }

    @Override
    public void apagar(@PathVariable String id) {
        cargoService.apagar(id);
    }
}
