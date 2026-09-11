package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.FinalizarCadastroColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;

public class FinalizarCadastroColaboradorUseCaseImpl
        implements FinalizarCadastroColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;

    public FinalizarCadastroColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway
    ) {
        this.cadastroGateway = cadastroGateway;
    }

    @Override
    public RetornoEtapaCadastro finalizarCadastro(
            final RequisicaoFinalizacaoCadastro requisicao) {

        if (requisicao == null) {
            throw new IllegalArgumentException(
                    "Requisição de finalização não pode ser nula"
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
                .setFotoPerfil(requisicao.urlFoto());

        cadastro.avancarPara(
                EtapaCadastro.FINALIZADO
        );

        cadastro = cadastroGateway.salvar(cadastro);

        return new RetornoEtapaCadastro(
                cadastro.getId(),
                cadastro.getEtapaAtual()
        );
    }
}