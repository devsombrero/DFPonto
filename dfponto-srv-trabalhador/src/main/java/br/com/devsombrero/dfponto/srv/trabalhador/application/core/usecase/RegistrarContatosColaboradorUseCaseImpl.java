package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoContatos;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.RegistrarContatosColaboradorUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;

public class RegistrarContatosColaboradorUseCaseImpl
        implements RegistrarContatosColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;

    public RegistrarContatosColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway
    ) {
        this.cadastroGateway = cadastroGateway;
    }

    @Override
    public RetornoEtapaCadastro preencherContatos(
            final RequisicaoContatos requisicao
    ) {
        if (requisicao == null) {
            throw new RequisicaoInvalidaException("Contatos não podem ser nulos");
        }

        CadastroColaborador cadastro =
                cadastroGateway.buscarPorId(
                        requisicao.cadastroId()
                ).orElseThrow(
                        () -> new EntidadeNotFoundException(
                                "Não foi encontrado um cadastro com esse cadastroId: " + requisicao.cadastroId()
                        )
                );

        cadastro.getColaborador()
                .setContatos(requisicao.contatos());

        cadastro.avancarPara(
                EtapaCadastro.ENDERECOS
        );

        cadastro = cadastroGateway.salvar(cadastro);

        return new RetornoEtapaCadastro(
                cadastro.getId(),
                cadastro.getEtapaAtual()
        );
    }
}
