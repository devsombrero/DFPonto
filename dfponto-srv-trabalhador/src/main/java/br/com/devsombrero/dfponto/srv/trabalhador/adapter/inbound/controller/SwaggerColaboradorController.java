package br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.request.*;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.response.ErroResponse;
import br.com.devsombrero.dfponto.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Paginado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Buscar colaborador por ID",
            description = "Retorna um colaborador com cadastro finalizado."
    )
    @ApiResponse(responseCode = "200", description = "Colaborador encontrado")
    @ApiResponse(
            responseCode = "404",
            description = "Colaborador não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class))
    )
    ResponseEntity<RetornoColaborador> buscarPorId(
            @Parameter(description = "ID do colaborador", required = true) String id
    );

    @PatchMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Atualizar colaborador",
            description = """
                Atualiza parcialmente um colaborador com cadastro finalizado.
                Campos nulos ou vazios mantêm o valor atual, inclusive dentro de endereço, contatos,
                documentos, RG e filiação. Publica o evento TRABALHADOR_ATUALIZADO.
                """
    )
    @ApiResponse(responseCode = "200", description = "Colaborador atualizado")
    @ApiResponse(
            responseCode = "400",
            description = "CPF ou PIS/PASEP inválido",
            content = @Content(schema = @Schema(implementation = ErroResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Colaborador não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class))
    )
    @ApiResponse(
            responseCode = "422",
            description = "CPF já cadastrado para outro colaborador",
            content = @Content(schema = @Schema(implementation = ErroResponse.class))
    )
    ResponseEntity<RetornoColaborador> atualizar(
            @Parameter(description = "ID do colaborador", required = true) String id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(schema = @Schema(implementation = AtualizacaoColaboradorRequest.class))
            )
            AtualizacaoColaboradorRequest request
    );

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Excluir colaborador",
            description = "Remove o colaborador e publica o evento TRABALHADOR_REMOVIDO."
    )
    @ApiResponse(responseCode = "204", description = "Colaborador excluído")
    @ApiResponse(
            responseCode = "404",
            description = "Colaborador não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class))
    )
    ResponseEntity<Void> apagar(
            @Parameter(description = "ID do colaborador", required = true) String id
    );
}
