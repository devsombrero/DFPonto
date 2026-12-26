package br.com.devsombrero.dfponto.srv.ferias.adapter.in.rest.ferias;

import br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto.RequisicaoFerias;
import br.com.devsombrero.dfponto.srv.ferias.adapter.in.dto.RequisicaoCancelamento;
import br.com.devsombrero.dfponto.srv.ferias.domain.dto.RetornoFerias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

@Tag(name = "FeriasController", description = "Endpoints de programação de férias dos vínculos")
public interface SwaggerFeriasController {

    @Operation(summary = "Buscar férias paginadas", description = "Retorna férias de forma paginada, das mais recentes para as mais antigas.")
    @ApiResponse(responseCode = "200", description = "Férias retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoFerias> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Programar férias", description = "Programa um período de férias de um vínculo e publica FERIAS_PROGRAMADAS.")
    @ApiResponse(responseCode = "201", description = "Férias programadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Vínculo inativo, período aquisitivo incompleto, saldo de 30 dias excedido, mais de 3 períodos ou sobreposição")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoFerias cadastrar(
            @RequestBody(description = "Dados das férias")
            RequisicaoFerias requisicao
    );

    @Operation(summary = "Buscar férias por ID", description = "Busca uma programação de férias pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Férias encontradas")
    @ApiResponse(responseCode = "404", description = "Férias não encontradas")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoFerias buscarPorId(@Parameter(description = "ID das férias", required = true) String id);

    @Operation(summary = "Buscar férias do vínculo", description = "Lista todas as férias de um vínculo, das mais recentes para as mais antigas, incluindo as canceladas.")
    @ApiResponse(responseCode = "200", description = "Férias retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetro ausente")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/vinculo")
    List<RetornoFerias> buscarPorVinculoId(
            @Parameter(description = "ID do vínculo", required = true) @RequestParam String vinculoId
    );

    @Operation(summary = "Alterar férias", description = "Altera parcialmente as férias e publica FERIAS_ALTERADAS. Campos ausentes mantêm o valor atual; o vínculo não muda. Férias canceladas não podem ser alteradas. Com o vínculo inativo, só é possível reduzir dias ou abono.")
    @ApiResponse(responseCode = "200", description = "Férias alteradas com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Férias não encontradas")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoFerias atualizar(
            @Parameter(description = "ID das férias", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoFerias requisicao
    );

    @Operation(summary = "Cancelar férias", description = "Cancela as férias com um motivo e publica FERIAS_CANCELADAS. O registro é mantido para histórico.")
    @ApiResponse(responseCode = "200", description = "Férias canceladas com sucesso")
    @ApiResponse(responseCode = "400", description = "Motivo ausente")
    @ApiResponse(responseCode = "404", description = "Férias não encontradas")
    @ApiResponse(responseCode = "422", description = "Férias já canceladas")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}/cancelamento")
    @ResponseStatus(HttpStatus.OK)
    RetornoFerias cancelar(
            @Parameter(description = "ID das férias", required = true) String id,
            @RequestBody(description = "Motivo do cancelamento")
            RequisicaoCancelamento requisicao
    );
}
