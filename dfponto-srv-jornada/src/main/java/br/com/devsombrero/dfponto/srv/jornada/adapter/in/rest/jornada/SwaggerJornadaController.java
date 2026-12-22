package br.com.devsombrero.dfponto.srv.jornada.adapter.in.rest.jornada;

import br.com.devsombrero.dfponto.srv.jornada.adapter.in.dto.RequisicaoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.dto.RetornoJornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@Tag(name = "JornadaController", description = "Endpoints de controle de Jornadas padrão")
public interface SwaggerJornadaController {

    @Operation(summary = "Buscar jornadas paginadas", description = "Retorna jornadas de forma paginada.")
    @ApiResponse(responseCode = "200", description = "Jornadas retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoJornada> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,

            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Cadastrar jornada", description = "Cadastra uma jornada padrão semanal com os 7 dias.")
    @ApiResponse(responseCode = "201", description = "Jornada cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Descrição já cadastrada ou regra da CLT violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoJornada cadastrar(
            @RequestBody(description = "Dados para cadastro da jornada")
            RequisicaoJornada requisicaoJornada
    );

    @Operation(summary = "Buscar jornada por ID", description = "Busca uma jornada pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Jornada encontrada")
    @ApiResponse(responseCode = "404", description = "Jornada não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoJornada buscarPorId(@Parameter(description = "ID da jornada", required = true) String id);

    @Operation(summary = "Buscar jornada por descrição", description = "Busca uma jornada pela descrição, sem diferenciar maiúsculas e minúsculas.")
    @ApiResponse(responseCode = "200", description = "Jornada encontrada")
    @ApiResponse(responseCode = "404", description = "Jornada não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/descricao")
    RetornoJornada buscarPorDescricao(@Parameter(description = "Descrição da jornada", required = true) String descricao);

    @Operation(summary = "Atualizar jornada", description = "Atualiza parcialmente os dados da jornada. Campos ausentes mantêm o valor atual; dias substitui a semana inteira.")
    @ApiResponse(responseCode = "200", description = "Jornada atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Jornada não encontrada")
    @ApiResponse(responseCode = "422", description = "Descrição pertence a outra jornada ou regra da CLT violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoJornada atualizar(
            @Parameter(description = "ID da jornada", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoJornada requisicaoJornada
    );

    @Operation(summary = "Excluir jornada", description = "Exclui uma jornada pelo seu identificador.")
    @ApiResponse(responseCode = "204", description = "Jornada excluída com sucesso")
    @ApiResponse(responseCode = "404", description = "Jornada não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID da jornada", required = true) String id);
}
