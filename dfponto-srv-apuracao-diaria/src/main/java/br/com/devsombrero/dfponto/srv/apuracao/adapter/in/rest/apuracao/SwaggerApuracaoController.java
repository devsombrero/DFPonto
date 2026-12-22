package br.com.devsombrero.dfponto.srv.apuracao.adapter.in.rest.apuracao;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.in.dto.RequisicaoReprocessamento;
import br.com.devsombrero.dfponto.srv.apuracao.domain.dto.RetornoApuracao;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "ApuracaoController", description = "Endpoints da apuração diária de ponto")
public interface SwaggerApuracaoController {

    @Operation(summary = "Buscar apuração por ID", description = "Busca uma apuração pelo identificador (vinculoId_data).")
    @ApiResponse(responseCode = "200", description = "Apuração encontrada")
    @ApiResponse(responseCode = "404", description = "Apuração não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoApuracao buscarPorId(@Parameter(description = "ID da apuração", required = true) String id);

    @Operation(summary = "Buscar apuração do dia", description = "Busca a apuração do vínculo em uma data.")
    @ApiResponse(responseCode = "200", description = "Apuração encontrada")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "404", description = "Apuração não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping(params = "data")
    RetornoApuracao buscarPorData(
            @Parameter(description = "ID do vínculo", required = true) String vinculoId,
            @Parameter(description = "Data (yyyy-MM-dd)", required = true) LocalDate data
    );

    @Operation(summary = "Buscar apurações do vínculo", description = "Lista as apurações do vínculo no período, em ordem de data, de forma paginada.")
    @ApiResponse(responseCode = "200", description = "Apurações retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoApuracao> buscarPorVinculo(
            @Parameter(description = "ID do vínculo", required = true) String vinculoId,
            @Parameter(description = "Data inicial inclusiva (yyyy-MM-dd)") LocalDate dataInicio,
            @Parameter(description = "Data final inclusiva (yyyy-MM-dd)") LocalDate dataFim,
            @Parameter(description = "Quantidade de registros por página") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero") int paginaAtual
    );

    @Operation(summary = "Reprocessar apurações", description = "Recalcula os dias do período (no máximo 62) e publica APURACAO_CALCULADA para cada dia apurado.")
    @ApiResponse(responseCode = "200", description = "Apurações recalculadas")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Vínculo não encontrado, período invertido, maior que 62 dias ou com datas futuras")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping("/reprocessamento")
    List<RetornoApuracao> reprocessar(@RequestBody(description = "Vínculo e período") RequisicaoReprocessamento requisicao);
}
