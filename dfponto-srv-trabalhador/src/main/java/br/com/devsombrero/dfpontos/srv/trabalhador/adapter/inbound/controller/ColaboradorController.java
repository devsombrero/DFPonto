package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.controller;

import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.*;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper;
import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.ColaboradorService;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.vo.Paginado;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper.toRequest;
import static br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper.toResponse;

@RestController
@RequestMapping(
        value = "/api/v1/colaboradores",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ColaboradorController implements SwaggerColaboradorController {

    @Autowired
    private ColaboradorService colaboradorService;

    @Override
    @PostMapping
    public ResponseEntity<RetornoEtapaCadastroResponse> iniciarCadastro() {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        toResponse(
                                colaboradorService.iniciarCadastro()
                        )
                );
    }

    @Override
    @PatchMapping(
            value = "/dados-pessoais",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RetornoEtapaCadastroResponse> registrarDadosPessoais(
            @RequestBody DadosPessoaisRequest request
    ) {

        return ResponseEntity
                .ok(
                        toResponse(
                                colaboradorService.registrarDadosPessoais(
                                        toRequest(request)
                                )
                        )
                );
    }

    @Override
    @PatchMapping(
            value = "/contatos",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RetornoEtapaCadastroResponse> registrarContato(
            @RequestBody ContatosRequest request
    ) {

        return ResponseEntity
                .ok(
                        toResponse(
                                colaboradorService.registrarContato(
                                        toRequest(request)
                                )
                        )
                );
    }

    @Override
    @PatchMapping(
            value = "/enderecos",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RetornoEtapaCadastroResponse> registrarEndereco(
            @RequestBody EnderecoRequest request
    ) {

        return ResponseEntity
                .ok(
                        toResponse(
                                colaboradorService.registrarEndereco(
                                        toRequest(request)
                                )
                        )
                );
    }

    @Override
    @PatchMapping(
            value = "/documentos",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RetornoEtapaCadastroResponse> registrarDocumentos(
            @RequestBody DocumentosRequest request
    ) {

        return ResponseEntity
                .ok(
                        toResponse(
                                colaboradorService.registrarDocumentos(
                                        toRequest(request)
                                )
                        )
                );
    }

    @Override
    @PatchMapping(
            value = "/finalizacao",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<RetornoEtapaCadastroResponse> finalizarCadastro(
            @RequestBody FinalizacaoCadastroRequest request
    ) {

        return ResponseEntity
                .ok(
                        toResponse(
                                colaboradorService.finalizarCadastro(
                                        toRequest(request)
                                )
                        )
                );
    }

    @Override
    @GetMapping
    public ResponseEntity<Paginado<RetornoColaborador>> buscarPorFiltros(
            @ModelAttribute BuscarColaboradorRequest request
    ) {

        Paginado<RetornoColaborador> resultado =
                colaboradorService.buscarPorFiltros(
                        request.toDomain()
                );

        return ResponseEntity.ok(
                resultado
        );
    }
}