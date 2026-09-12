    package br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.controller;

    import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.request.*;
    import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.dto.response.RetornoEtapaCadastroResponse;
    import br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.service.ColaboradorService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.RestController;

    import static br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper.toRequest;
    import static br.com.devsombrero.dfpontos.srv.trabalhador.adapter.inbound.mapper.ColaboradorInboundMapper.toResponse;

    @RestController
    @RequestMapping("/api/v1/colaboradores")
    public class ColaboradorController implements SwaggerColaboradorController{

        @Autowired
        ColaboradorService colaboradorService;

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> iniciarCadastro() {
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    toResponse(colaboradorService.iniciarCadastro())
            );
        }

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> registrarDadosPessoais(DadosPessoaisRequest request) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    toResponse(colaboradorService.registrarDadosPessoais(
                            toRequest(request)
                    ))
            );
        }

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> registrarContato(ContatosRequest request) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    toResponse(colaboradorService.registrarContato(
                            toRequest(request)
                    ))
            );
        }

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> registrarEndereco(EnderecoRequest request) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    toResponse(colaboradorService.registrarEndereco(
                            toRequest(request)
                    ))
            );
        }

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> registrarDocumentos(DocumentosRequest request) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    toResponse(colaboradorService.registrarDocumentos(
                            toRequest(request)
                    ))
            );
        }

        @Override
        public ResponseEntity<RetornoEtapaCadastroResponse> finalizarCadastro(FinalizacaoCadastroRequest request) {
            return ResponseEntity.status(HttpStatus.OK).body(
                    toResponse(colaboradorService.finalizarCadastro(
                            toRequest(request)
                    ))
            );
        }
    }
