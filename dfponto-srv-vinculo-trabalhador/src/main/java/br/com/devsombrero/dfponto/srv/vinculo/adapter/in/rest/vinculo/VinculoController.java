package br.com.devsombrero.dfponto.srv.vinculo.adapter.in.rest.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto.Cadastro;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto.RequisicaoDesligamento;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto.RequisicaoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.service.VinculoService;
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
@RequestMapping("/api/v1/vinculos")
@RequiredArgsConstructor
public class VinculoController implements SwaggerVinculoController {

    private final VinculoService vinculoService;

    @Override
    public Paginado<RetornoVinculo> buscarPaginado(int tamanhoPagina, int paginaAtual) {
        return vinculoService.buscarPaginado(tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoVinculo cadastrar(
            @Validated({Cadastro.class, Default.class}) @RequestBody RequisicaoVinculo requisicaoVinculo
    ) {
        return vinculoService.cadastrar(requisicaoVinculo.toDomain());
    }

    @Override
    public RetornoVinculo buscarPorId(@PathVariable String id) {
        return vinculoService.buscarPorId(id);
    }

    @Override
    public List<RetornoVinculo> buscarPorTrabalhadorId(@RequestParam String trabalhadorId) {
        return vinculoService.buscarPorTrabalhadorId(trabalhadorId);
    }

    @Override
    public RetornoVinculo atualizar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoVinculo requisicaoVinculo
    ) {
        return vinculoService.atualizar(id, requisicaoVinculo.toDomain());
    }

    @Override
    public RetornoVinculo desligar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoDesligamento requisicao
    ) {
        return vinculoService.desligar(id, requisicao.dataDemissao(), requisicao.motivoDesligamento());
    }

    @Override
    public void apagar(@PathVariable String id) {
        vinculoService.apagar(id);
    }
}
