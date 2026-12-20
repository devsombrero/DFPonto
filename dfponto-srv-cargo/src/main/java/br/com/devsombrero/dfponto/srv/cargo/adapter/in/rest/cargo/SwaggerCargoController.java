package br.com.devsombrero.dfponto.srv.cargo.adapter.in.rest.cargo;

import br.com.devsombrero.dfponto.srv.cargo.adapter.in.dto.RequisicaoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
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

@Tag(name = "CargoController", description = "Endpoints de controle de Cargos")
public interface SwaggerCargoController {

    @Operation(summary = "Buscar cargos paginados", description = "Retorna cargos de forma paginada, com filtro opcional por status.")
    @ApiResponse(responseCode = "200", description = "Cargos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoCargo> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,

            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual,

            @Parameter(description = "Filtra pelo status do cargo")
            @RequestParam(required = false) StatusCargo status
    );

    @Operation(summary = "Cadastrar cargo", description = "Cadastra um novo cargo com status ATIVO.")
    @ApiResponse(responseCode = "201", description = "Cargo cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Nome já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoCargo cadastrar(
            @RequestBody(description = "Dados para cadastro do cargo")
            RequisicaoCargo requisicaoCargo
    );

    @Operation(summary = "Buscar cargo por ID", description = "Busca um cargo pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Cargo encontrado")
    @ApiResponse(responseCode = "404", description = "Cargo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoCargo buscarPorId(@Parameter(description = "ID do cargo", required = true) String id);

    @Operation(summary = "Atualizar cargo", description = "Atualiza parcialmente os dados do cargo. Campos ausentes mantêm o valor atual.")
    @ApiResponse(responseCode = "200", description = "Cargo atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Cargo não encontrado")
    @ApiResponse(responseCode = "422", description = "Nome pertence a outro cargo")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoCargo atualizar(
            @Parameter(description = "ID do cargo", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoCargo requisicaoCargo
    );

    @Operation(summary = "Excluir cargo", description = "Exclui um cargo pelo seu identificador.")
    @ApiResponse(responseCode = "204", description = "Cargo excluído com sucesso")
    @ApiResponse(responseCode = "404", description = "Cargo não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID do cargo", required = true) String id);
}
