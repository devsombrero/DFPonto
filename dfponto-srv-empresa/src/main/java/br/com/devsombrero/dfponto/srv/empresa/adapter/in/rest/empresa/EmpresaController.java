package br.com.devsombrero.dfponto.srv.empresa.adapter.in.rest.empresa;

import br.com.devsombrero.dfponto.srv.empresa.adapter.in.dto.RequisicaoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.empresa.domain.service.EmpresaService;
import br.com.devsombrero.dfponto.srv.empresa.adapter.in.dto.Cadastro;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/empresas")
@RequiredArgsConstructor
public class EmpresaController implements SwaggerEmpresaController {

    private final EmpresaService empresaService;

    @Override
    public Paginado<RetornoEmpresa> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return empresaService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoEmpresa cadastrar(@Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoEmpresa requisicaoEmpresa) {
        return empresaService.cadastrar(requisicaoEmpresa.toDomain());
    }

    @Override
    public RetornoEmpresa buscarPorId(@PathVariable String id) {
        return empresaService.buscarPorId(id);
    }

    @Override
    public RetornoEmpresa buscarPorCnpj(@RequestParam String cnpj) {
        return empresaService.buscarPorCnpj(cnpj);
    }

    @Override
    public RetornoEmpresa atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoEmpresa requisicaoEmpresa
    ) {
        return empresaService.atualizar(id, requisicaoEmpresa.toDomain());
    }

    @Override
    public void apagar(@PathVariable String id) {
        empresaService.apagar(id);
    }
}
