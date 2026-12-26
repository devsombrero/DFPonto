package br.com.devsombrero.dfponto.srv.ferias.adapter.in.rest.ferias;

import br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto.RequisicaoFerias;
import br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto.RequisicaoCancelamento;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.ferias.domain.service.FeriasService;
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
@RequestMapping("/api/v1/ferias")
@RequiredArgsConstructor
public class FeriasController implements SwaggerFeriasController {

    private final FeriasService feriasService;

    @Override
    public Paginado<RetornoFerias> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return feriasService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoFerias cadastrar(
            @Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoFerias requisicao
    ) {
        return feriasService.cadastrar(requisicao.toDomain());
    }

    @Override
    public RetornoFerias buscarPorId(@PathVariable String id) {
        return feriasService.buscarPorId(id);
    }

    @Override
    public List<RetornoFerias> buscarPorVinculoId(@RequestParam String vinculoId) {
        return feriasService.buscarPorVinculoId(vinculoId);
    }

    @Override
    public RetornoFerias atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoFerias requisicao
    ) {
        return feriasService.atualizar(id, requisicao.toDomain());
    }

    @Override
    public RetornoFerias cancelar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoCancelamento requisicao
    ) {
        return feriasService.cancelar(id, requisicao.motivo());
    }
}
