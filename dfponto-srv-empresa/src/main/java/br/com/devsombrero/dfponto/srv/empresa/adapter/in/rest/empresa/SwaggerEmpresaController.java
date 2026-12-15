package br.com.devsombrero.dfponto.srv.empresa.adapter.in.rest.empresa;

import br.com.devsombrero.dfponto.srv.empresa.adapter.in.dto.RequisicaoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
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

@Tag(name = "EmpresaController", description = "Endpoints de controle de Empresas (empregadores)")
public interface SwaggerEmpresaController {

    @Operation(summary = "Buscar empresas paginadas", description = "Retorna empresas de forma paginada.")
    @ApiResponse(responseCode = "200", description = "Empresas retornadas com sucesso")
    @ApiResponse(responseCode = "400", description = "Parâmetros inválidos")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping
    Paginado<RetornoEmpresa> buscarPaginado(
            @Parameter(description = "Quantidade de registros por página")
            @RequestParam(defaultValue = "10") int tamanhoPagina,

            @Parameter(description = "Número da página, começando em zero")
            @RequestParam(defaultValue = "0") int paginaAtual
    );

    @Operation(summary = "Cadastrar empresa", description = "Cadastra um novo empregador com status ATIVA.")
    @ApiResponse(responseCode = "201", description = "Empresa cadastrada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "422", description = "CNPJ já cadastrado")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RetornoEmpresa cadastrar(
            @RequestBody(description = "Dados para cadastro da empresa")
            RequisicaoEmpresa requisicaoEmpresa
    );

    @Operation(summary = "Buscar empresa por ID", description = "Busca uma empresa pelo seu identificador.")
    @ApiResponse(responseCode = "200", description = "Empresa encontrada")
    @ApiResponse(responseCode = "404", description = "Empresa não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/{id}")
    RetornoEmpresa buscarPorId(@Parameter(description = "ID da empresa", required = true) String id);

    @Operation(summary = "Buscar empresa por CNPJ", description = "Busca uma empresa pelo CNPJ, somente dígitos.")
    @ApiResponse(responseCode = "200", description = "Empresa encontrada")
    @ApiResponse(responseCode = "404", description = "Empresa não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @GetMapping("/cnpj")
    RetornoEmpresa buscarPorCnpj(@Parameter(description = "CNPJ da empresa", required = true) String cnpj);

    @Operation(summary = "Atualizar empresa", description = "Atualiza parcialmente os dados da empresa. Campos ausentes mantêm o valor atual.")
    @ApiResponse(responseCode = "200", description = "Empresa atualizada com sucesso")
    @ApiResponse(responseCode = "404", description = "Empresa não encontrada")
    @ApiResponse(responseCode = "422", description = "CNPJ pertence a outra empresa")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    RetornoEmpresa atualizar(
            @Parameter(description = "ID da empresa", required = true) String id,
            @RequestBody(description = "Campos a atualizar")
            RequisicaoEmpresa requisicaoEmpresa
    );

    @Operation(summary = "Excluir empresa", description = "Exclui uma empresa pelo seu identificador.")
    @ApiResponse(responseCode = "204", description = "Empresa excluída com sucesso")
    @ApiResponse(responseCode = "404", description = "Empresa não encontrada")
    @ApiResponse(responseCode = "500", description = "Erro interno do servidor")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void apagar(@Parameter(description = "ID da empresa", required = true) String id);
}
