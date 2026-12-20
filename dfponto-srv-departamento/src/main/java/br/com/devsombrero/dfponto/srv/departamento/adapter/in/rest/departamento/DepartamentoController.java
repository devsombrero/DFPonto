package br.com.devsombrero.dfponto.srv.departamento.adapter.in.rest.departamento;

import br.com.devsombrero.dfponto.srv.departamento.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.departamento.adapter.in.dto.RequisicaoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.departamento.domain.service.DepartamentoService;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/departamentos")
@RequiredArgsConstructor
public class DepartamentoController implements SwaggerDepartamentoController {

    private final DepartamentoService departamentoService;

    @Override
    public Paginado<RetornoDepartamento> buscarPaginado(int tamanhoPagina, int paginaAtual, StatusDepartamento status) {
        return departamentoService.buscarPaginado(tamanhoPagina, paginaAtual, status);
    }

    @Override
    public RetornoDepartamento cadastrar(@Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoDepartamento requisicaoDepartamento) {
        return departamentoService.cadastrar(requisicaoDepartamento.toDomain());
    }

    @Override
    public RetornoDepartamento buscarPorId(@PathVariable String id) {
        return departamentoService.buscarPorId(id);
    }

    @Override
    public RetornoDepartamento buscarPorCodigo(@RequestParam String codigo) {
        return departamentoService.buscarPorCodigo(codigo);
    }

    @Override
    public RetornoDepartamento atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoDepartamento requisicaoDepartamento
    ) {
        return departamentoService.atualizar(id, requisicaoDepartamento.toDomain());
    }

    @Override
    public void apagar(@PathVariable String id) {
        departamentoService.apagar(id);
    }
}
