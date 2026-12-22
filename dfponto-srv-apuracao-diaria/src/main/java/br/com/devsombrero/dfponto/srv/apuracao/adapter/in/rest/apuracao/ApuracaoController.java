package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.rest.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.in.dto.RequisicaoReprocessamento;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.apuracao.domain.service.ApuracaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/apuracoes")
@RequiredArgsConstructor
public class ApuracaoController implements SwaggerApuracaoController {

    private final ApuracaoService apuracaoService;

    @Override
    public RetornoApuracao buscarPorId(@PathVariable String id) {
        return apuracaoService.buscarPorId(id);
    }

    @Override
    public RetornoApuracao buscarPorData(
            @RequestParam String vinculoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return apuracaoService.buscarPorData(vinculoId, data);
    }

    @Override
    public Paginado<RetornoApuracao> buscarPorVinculo(
            @RequestParam String vinculoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @RequestParam(defaultValue = "0") int paginaAtual
    ) {
        return apuracaoService.buscarPorVinculo(vinculoId, dataInicio, dataFim, tamanhoPagina, paginaAtual);
    }

    @Override
    public List<RetornoApuracao> reprocessar(@Validated @RequestBody RequisicaoReprocessamento requisicao) {
        return apuracaoService.reprocessar(requisicao.vinculoId(), requisicao.dataInicio(), requisicao.dataFim());
    }
}
