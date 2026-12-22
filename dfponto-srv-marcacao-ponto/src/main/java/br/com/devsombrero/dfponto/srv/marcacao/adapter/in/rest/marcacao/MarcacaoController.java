package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.rest.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto.RequisicaoDesconsideracao;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto.RequisicaoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.marcacao.domain.service.MarcacaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/marcacoes")
@RequiredArgsConstructor
public class MarcacaoController implements SwaggerMarcacaoController {

    private final MarcacaoService marcacaoService;

    @Override
    public RetornoMarcacao registrar(@Validated @RequestBody RequisicaoMarcacao requisicaoMarcacao) {
        return marcacaoService.registrar(requisicaoMarcacao.toDomain());
    }

    @Override
    public RetornoMarcacao buscarPorId(@PathVariable String id) {
        return marcacaoService.buscarPorId(id);
    }

    @Override
    public Paginado<RetornoMarcacao> buscarPorVinculo(
            @RequestParam String vinculoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @RequestParam(defaultValue = "0") int paginaAtual
    ) {
        return marcacaoService.buscarPorVinculo(vinculoId, dataInicio, dataFim, tamanhoPagina, paginaAtual);
    }

    @Override
    public RetornoMarcacao desconsiderar(
            @PathVariable String id,
            @Validated @RequestBody RequisicaoDesconsideracao requisicao
    ) {
        return marcacaoService.desconsiderar(id, requisicao.justificativa());
    }
}
