package br.com.devsombrero.dfponto.srv.departamento.adapter.in.rest.departamento;

import br.com.devsombrero.dfponto.srv.departamento.adapter.in.dto.RequisicaoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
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

@Tag(name = "DepartamentoController", description = "Endpoints de controle de Departamentos")
public interface SwaggerDepartamentoController {

    @Operation(summary = "Buscar departamentos paginados", description = "Retorna departamentos de forma paginada, com filtro opcional por status.")
    @ApiResponse(responseCode = "200", description = "Departamentos retornados com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoDepartamento> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,

            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual,

            @Parameter(description = "Filtra pelo status do departamento")
            @RequestParam(required = false) StatusDepartamento status
    );

    @Operation(summary = "Cadastrar departamento", description = "Cadastra um novo departamento com status ATIVO.")
    @ApiResponse(responseCode = "201", description = "Departamento cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "Código já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoDepartamento cadastrar(
            @RequestBody(description = "Dados para cadastro do departamento")
            RequisicaoDepartamento requisicaoDepartamento
    );

    @Operation(summary = "Buscar departamento por ID", description = "Busca um departamento pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Departamento encontrado")
    @ApiResponse(responseCode = "404", description = "Departamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoDepartamento buscarPorId(@Parameter(description = "ID do departamento", required = true) String id);

    @Operation(summary = "Buscar departamento por código", description = "Busca um departamento pelo seu código.")
    @ApiResponse(responseCode = "200", description = "Departamento encontrado")
    @ApiResponse(responseCode = "400", description = "Código não informado")
    @ApiResponse(responseCode = "404", description = "Departamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/codigo")
    RetornoDepartamento buscarPorCodigo(@Parameter(description = "Código do departamento", required = true) String codigo);

    @Operation(summary = "Atualizar departamento", description = "Atualiza parcialmente os dados do departamento. Campos ausentes mantêm o valor atual.")
    @ApiResponse(responseCode = "200", description = "Departamento atualizado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Departamento não encontrado")
    @ApiResponse(responseCode = "422", description = "Código pertence a outro departamento")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoDepartamento atualizar(
            @Parameter(description = "ID do departamento", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoDepartamento requisicaoDepartamento
    );

    @Operation(summary = "Excluir departamento", description = "Exclui um departamento pelo seu identificador.")
    @ApiResponse(responseCode = "204", description = "Departamento excluído com sucesso")
    @ApiResponse(responseCode = "404", description = "Departamento não encontrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID do departamento", required = true) String id);
}
