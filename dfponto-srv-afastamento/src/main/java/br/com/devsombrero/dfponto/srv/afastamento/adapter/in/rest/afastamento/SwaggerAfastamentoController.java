package br.com.devsombrero.dfponto.srv.afastamento.adapter.in.rest.afastamento;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto.RequisicaoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.in.dto.RequisicaoCancelamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.dto.RetornoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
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

@Tag(name = "AfastamentoController", description = "Endpoints de licenças, atestados e demais afastamentos dos vínculos")
public interface SwaggerAfastamentoController {

    @Operation(summary = "Buscar afastamentos paginados", description = "Retorna afastamentos de forma paginada, dos mais recentes para os mais antigos.")
    @ApiResponse(responseCode = "200", description = "Afastamentos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoAfastamento> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Registrar afastamento", description = "Registra uma licença ou atestado de um vínculo e publica AFASTAMENTO_REGISTRADO.")
    @ApiResponse(responseCode = "201", description = "Afastamento registrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Vínculo inativo, período inválido, acima do limite do tipo ou sobreposto")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoAfastamento cadastrar(
            @RequestBody(description = "Dados do afastamento")
            RequisicaoAfastamento requisicao
    );

    @Operation(summary = "Buscar afastamento por ID", description = "Busca um afastamento pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Afastamento encontrado")
    @ApiResponse(responseCode = "404", description = "Afastamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoAfastamento buscarPorId(@Parameter(description = "ID do afastamento", required = true) String id);

    @Operation(summary = "Buscar afastamentos do vínculo", description = "Lista todos os afastamentos de um vínculo, do mais recente para o mais antigo, incluindo os cancelados.")
    @ApiResponse(responseCode = "200", description = "Afastamentos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetro ausente")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/vinculo")
    List<RetornoAfastamento> buscarPorVinculoId(
            @Parameter(description = "ID do vínculo", required = true) @RequestParam String vinculoId
    );

    @Operation(summary = "Atualizar afastamento", description = "Atualiza parcialmente o afastamento e publica AFASTAMENTO_ATUALIZADO. Campos ausentes mantêm o valor atual; o vínculo não muda. Afastamento cancelado não pode ser alterado. Com o vínculo inativo, só é possível antecipar ou definir a data de fim.")
    @ApiResponse(responseCode = "200", description = "Afastamento atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Afastamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Regra de negócio violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoAfastamento atualizar(
            @Parameter(description = "ID do afastamento", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoAfastamento requisicao
    );

    @Operation(summary = "Cancelar afastamento", description = "Cancela o afastamento com um motivo e publica AFASTAMENTO_CANCELADO. O registro é mantido para histórico.")
    @ApiResponse(responseCode = "200", description = "Afastamento cancelado com sucesso")
    @ApiResponse(responseCode = "400", description = "Motivo ausente")
    @ApiResponse(responseCode = "404", description = "Afastamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Afastamento já cancelado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}/cancelamento")
    @ResponseStatus(HttpStatus.OK)
    RetornoAfastamento cancelar(
            @Parameter(description = "ID do afastamento", required = true) String id,
            @RequestBody(description = "Motivo do cancelamento")
            RequisicaoCancelamento requisicao
    );
}
