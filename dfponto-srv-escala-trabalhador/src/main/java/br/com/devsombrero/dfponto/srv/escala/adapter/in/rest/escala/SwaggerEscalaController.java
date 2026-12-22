package br.com.devsombrero.dfponto.srv.escala.adapter.in.rest.escala;

import br.com.devsombrero.dfponto.srv.escala.adapter.in.dto.RequisicaoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.dto.RetornoEscala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "EscalaController", description = "Endpoints de controle das escalas (qual jornada cada vínculo segue)")
public interface SwaggerEscalaController {

    @Operation(summary = "Buscar escalas paginadas", description = "Retorna escalas de forma paginada, das mais recentes para as mais antigas.")
    @ApiResponse(responseCode = "200", description = "Escalas retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoEscala> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Cadastrar escala", description = "Define a jornada que um vínculo segue a partir de uma data e publica ESCALA_CRIADA.")
    @ApiResponse(responseCode = "201", description = "Escala cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Vínculo inativo, jornada inexistente, período inválido ou sobreposto")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoEscala cadastrar(
            @RequestBody(description = "Dados para cadastro da escala")
            RequisicaoEscala requisicaoEscala
    );

    @Operation(summary = "Buscar escala por ID", description = "Busca uma escala pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Escala encontrada")
    @ApiResponse(responseCode = "404", description = "Escala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoEscala buscarPorId(@Parameter(description = "ID da escala", required = true) String id);

    @Operation(summary = "Buscar escalas do vínculo", description = "Lista todas as escalas de um vínculo, da mais recente para a mais antiga.")
    @ApiResponse(responseCode = "200", description = "Escalas retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetro ausente")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/vinculo")
    List<RetornoEscala> buscarPorVinculoId(
            @Parameter(description = "ID do vínculo", required = true) @RequestParam String vinculoId
    );

    @Operation(summary = "Buscar escala vigente", description = "Retorna a escala do vínculo vigente na data informada. Sem data, usa o dia atual.")
    @ApiResponse(responseCode = "200", description = "Escala vigente encontrada")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "404", description = "Nenhuma escala vigente na data")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/vigente")
    RetornoEscala buscarVigente(
            @Parameter(description = "ID do vínculo", required = true) @RequestParam String vinculoId,
            @Parameter(description = "Data no formato AAAA-MM-DD")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    );

    @Operation(summary = "Atualizar escala", description = "Atualiza parcialmente a escala. Campos ausentes mantêm o valor atual; o vínculo não muda. Com o vínculo inativo, só é possível antecipar ou definir a data de fim.")
    @ApiResponse(responseCode = "200", description = "Escala atualizada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Escala não encontrada")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoEscala atualizar(
            @Parameter(description = "ID da escala", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoEscala requisicaoEscala
    );

    @Operation(summary = "Excluir escala", description = "Exclui uma escala e publica ESCALA_REMOVIDA.")
    @ApiResponse(responseCode = "204", description = "Escala excluída com sucesso")
    @ApiResponse(responseCode = "404", description = "Escala não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID da escala", required = true) String id);
}
