package br.com.devsombrero.dfponto.srv.afastamento.adapter.in.rest.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto.RequisicaoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto.RequisicaoCancelamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.afastamento.domain.service.AfastamentoService;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/afastamentos")
@RequiredArgsConstructor
public class AfastamentoController implements SwaggerAfastamentoController {

    private final AfastamentoService afastamentoService;

    @Override
    public Paginado<RetornoAfastamento> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return afastamentoService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoAfastamento cadastrar(
            @Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoAfastamento requisicao
    ) {
        return afastamentoService.cadastrar(requisicao.toDomain());
    }

    @Override
    public RetornoAfastamento buscarPorId(@PathVariable String id) {
        return afastamentoService.buscarPorId(id);
    }

    @Override
    public List<RetornoAfastamento> buscarPorVinculoId(@RequestParam String vinculoId) {
        return afastamentoService.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoAfastamento atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoAfastamento requisicao
    ) {
        return afastamentoService.atualizar(id, requisicao.toDomain());
    }

    @Override
    public RetornoAfastamento cancelar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoCancelamento requisicao
    ) {
        return afastamentoService.cancelar(id, requisicao.motivo());
    }
}
