package br.com.devsombrero.dfponto.srv.marcacao.adapter.in.rest.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto.RequisicaoDesconsideracao;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.in.dto.RequisicaoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;

@Tag(name = "MarcacaoController", description = "Endpoints das marcações de ponto (batidas)")
public interface SwaggerMarcacaoController {

    @Operation(summary = "Registrar marcação", description = "Registra uma batida do vínculo, gera o NSR sequencial e publica MARCACAO_REGISTRADA. Os segundos são descartados.")
    @ApiResponse(responseCode = "201", description = "Marcação registrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Vínculo inativo, data futura ou anterior à admissão, minuto já marcado ou AJUSTE sem justificativa")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoMarcacao registrar(@RequestBody(description = "Dados da marcação") RequisicaoMarcacao requisicaoMarcacao);

    @Operation(summary = "Buscar marcação por ID", description = "Busca uma marcação pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Marcação encontrada")
    @ApiResponse(responseCode = "404", description = "Marcação não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoMarcacao buscarPorId(@Parameter(description = "ID da marcação", required = true) String id);

    @Operation(summary = "Buscar marcações do vínculo", description = "Lista as marcações do vínculo no período, em ordem de data e hora, de forma paginada.")
    @ApiResponse(responseCode = "200", description = "Marcações retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoMarcacao> buscarPorVinculo(
            @Parameter(description = "ID do vínculo", required = true) String vinculoId,
            @Parameter(description = "Data inicial inclusiva (yyyy-MM-dd)") LocalDate dataInicio,
            @Parameter(description = "Data final inclusiva (yyyy-MM-dd)") LocalDate dataFim,
            @Parameter(description = "Quantidade de registros por página") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero") int paginaAtual
    );

    @Operation(summary = "Desconsiderar marcação", description = "Marca a batida como DESCONSIDERADA com justificativa e publica MARCACAO_DESCONSIDERADA. Marcações nunca são alteradas nem excluídas.")
    @ApiResponse(responseCode = "200", description = "Marcação desconsiderada com sucesso")
    @ApiResponse(responseCode = "400", description = "Justificativa ausente")
    @ApiResponse(responseCode = "404", description = "Marcação não encontrada")
    @ApiResponse(responseCode = "422", description = "Marcação já desconsiderada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}/desconsideracao")
    RetornoMarcacao desconsiderar(
            @Parameter(description = "ID da marcação", required = true) String id,
            @RequestBody(description = "Justificativa da desconsideração") RequisicaoDesconsideracao requisicao
    );
}
