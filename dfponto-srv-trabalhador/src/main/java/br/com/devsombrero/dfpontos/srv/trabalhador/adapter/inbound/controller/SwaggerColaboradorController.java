package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Cadastro de Colaborador",
        description = """
                API responsável pelo fluxo de onboarding de colaboradores.
                
                Fluxo:
                1. Iniciar cadastro
                2. Dados pessoais
                3. Contatos
                4. Endereço
                5. Documentos
                6. Finalização
                """
)
public interface SwaggerColaboradorController {

    @PostMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Iniciar cadastro",
            description = "Cria um novo processo de cadastro de colaborador."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Cadastro iniciado com sucesso"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> iniciarCadastro();

    @PatchMapping(
            value = "/dados-pessoais",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Registrar dados pessoais",
            description = "Preenche a etapa de dados pessoais do colaborador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Dados pessoais registrados com sucesso"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Requisição inválida"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> registrarDadosPessoais(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            schema = @Schema(
                                    implementation = DadosPessoaisRequest.class
                            )
                    )
            )
            @RequestBody DadosPessoaisRequest request
    );

    @PatchMapping(
            value = "/contatos",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Registrar contatos",
            description = "Preenche telefones, e-mails e demais contatos."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Contatos registrados com sucesso"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> registrarContato(
            @RequestBody ContatosRequest request
    );

    @PatchMapping(
            value = "/enderecos",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Registrar endereço",
            description = "Preenche os dados de endereço do colaborador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Endereço registrado com sucesso"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> registrarEndereco(
            @RequestBody EnderecoRequest request
    );

    @PatchMapping(
            value = "/documentos",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Registrar documentos",
            description = "Preenche os documentos obrigatórios do colaborador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Documentos registrados com sucesso"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> registrarDocumentos(
            @RequestBody DocumentosRequest request
    );

    @PatchMapping(
            value = "/finalizacao",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Finalizar cadastro",
            description = "Finaliza o processo de onboarding do colaborador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Cadastro finalizado com sucesso"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Cadastro não encontrado"
    )
    ResponseEntity<RetornoEtapaCadastroResponse> finalizarCadastro(
            @RequestBody FinalizacaoCadastroRequest request
    );

    @GetMapping(
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Buscar colaboradores",
            description = """
                Realiza a busca paginada de colaboradores utilizando os filtros informados.
                """
    )
    @ApiResponse(
            responseCode = "200",
            description = "Consulta realizada com sucesso"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Parâmetros inválidos"
    )
    ResponseEntity<Paginado<RetornoColaborador>> buscarPorFiltros(
            @ParameterObject
            @ModelAttribute BuscarColaboradorRequest request
    );
}