package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDocumentos;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDocumentosColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;

public class RegistrarDocumentosColaboradorUseCaseImpl
        implements RegistrarDocumentosColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;

    public RegistrarDocumentosColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway
    ) {
        this.cadastroGateway = cadastroGateway;
    }

    @Override
    public RetornoEtapaCadastro preencherDocumentos(
            final RequisicaoDocumentos requisicao
    ) {

        if (requisicao == null) {
            throw new IllegalArgumentException(
                    "Documentos não podem ser nulos"
            );
        }

        CadastroColaborador cadastro =
                cadastroGateway.buscarPorId(
                        requisicao.cadastroId()
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Não foi encontrado um cadastro com esse cadastroId."
                        )
                );

        cadastro.getColaborador()
                .setDocumentos(requisicao.documentos());

        cadastro.avancarPara(
                EtapaCadastro.FOTO
        );

        cadastro = cadastroGateway.salvar(cadastro);

        return new RetornoEtapaCadastro(
                cadastro.getId(),
                cadastro.getEtapaAtual()
        );
    }
}