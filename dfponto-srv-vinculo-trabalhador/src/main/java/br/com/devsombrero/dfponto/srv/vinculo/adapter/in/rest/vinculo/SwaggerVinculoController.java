package br.com.devsombrero.dfponto.srv.vinculo.adapter.in.rest.vinculo;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto.RequisicaoDesligamento;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.in.dto.RequisicaoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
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

import java.util.List;

@Tag(name = "VinculoController", description = "Endpoints de controle dos vínculos (contratos CLT)")
public interface SwaggerVinculoController {

    @Operation(summary = "Buscar vínculos paginados", description = "Retorna vínculos de forma paginada, dos mais recentes para os mais antigos.")
    @ApiResponse(responseCode = "200", description = "Vínculos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoVinculo> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,
            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Cadastrar vínculo", description = "Cadastra um contrato de trabalho com status ATIVO e publica VINCULO_CRIADO.")
    @ApiResponse(responseCode = "201", description = "Vínculo cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Referência indisponível, matrícula duplicada, vínculo ativo existente ou prazo de contrato inválido")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoVinculo cadastrar(
            @RequestBody(description = "Dados para cadastro do vínculo")
            RequisicaoVinculo requisicaoVinculo
    );

    @Operation(summary = "Buscar vínculo por ID", description = "Busca um vínculo pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Vínculo encontrado")
    @ApiResponse(responseCode = "404", description = "Vínculo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoVinculo buscarPorId(@Parameter(description = "ID do vínculo", required = true) String id);

    @Operation(summary = "Buscar vínculos do trabalhador", description = "Lista todos os vínculos de um trabalhador, do mais recente para o mais antigo.")
    @ApiResponse(responseCode = "200", description = "Vínculos retornados com sucesso")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/trabalhador")
    List<RetornoVinculo> buscarPorTrabalhadorId(
            @Parameter(description = "ID do trabalhador", required = true) @RequestParam String trabalhadorId
    );

    @Operation(summary = "Atualizar vínculo", description = "Atualiza parcialmente o vínculo. Campos ausentes mantêm o valor atual; trabalhador e empresa não mudam.")
    @ApiResponse(responseCode = "200", description = "Vínculo atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Vínculo não encontrado")
    @ApiResponse(responseCode = "422", description = "Vínculo desligado ou regra de negócio violada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoVinculo atualizar(
            @Parameter(description = "ID do vínculo", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoVinculo requisicaoVinculo
    );

    @Operation(summary = "Desligar vínculo", description = "Registra a demissão, muda o status para DESLIGADO e publica VINCULO_DESLIGADO.")
    @ApiResponse(responseCode = "200", description = "Vínculo desligado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Vínculo não encontrado")
    @ApiResponse(responseCode = "422", description = "Vínculo já desligado ou demissão anterior à admissão")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}/desligamento")
    @ResponseStatus(HttpStatus.OK)
    RetornoVinculo desligar(
            @Parameter(description = "ID do vínculo", required = true) String id,
            @RequestBody(description = "Data e motivo do desligamento")
            RequisicaoDesligamento requisicao
    );

    @Operation(summary = "Excluir vínculo", description = "Exclui um vínculo e publica VINCULO_REMOVIDO.")
    @ApiResponse(responseCode = "204", description = "Vínculo excluído com sucesso")
    @ApiResponse(responseCode = "404", description = "Vínculo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID do vínculo", required = true) String id);
}
