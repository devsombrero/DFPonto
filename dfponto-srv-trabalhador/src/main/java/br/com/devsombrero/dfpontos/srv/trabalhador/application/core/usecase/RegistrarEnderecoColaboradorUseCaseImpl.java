package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoEndereco;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarEnderecoColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;

public class RegistrarEnderecoColaboradorUseCaseImpl
        implements RegistrarEnderecoColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;

    public RegistrarEnderecoColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway
    ) {
        this.cadastroGateway = cadastroGateway;
    }

    @Override
    public RetornoEtapaCadastro preencherEndereco(
            final RequisicaoEndereco requisicao) {

        if (requisicao == null) {
            throw new IllegalArgumentException("Endereço não pode ser nulo");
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
                .setEndereco(requisicao.endereco());

        cadastro.avancarPara(
                EtapaCadastro.DOCUMENTOS
        );

        cadastro = cadastroGateway.salvar(cadastro);

        return new RetornoEtapaCadastro(
                cadastro.getId(),
                cadastro.getEtapaAtual()
        );


    }
}