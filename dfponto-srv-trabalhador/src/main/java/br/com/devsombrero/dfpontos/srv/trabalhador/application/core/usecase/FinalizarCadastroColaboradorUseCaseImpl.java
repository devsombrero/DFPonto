package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.FinalizarCadastroColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.ColaboradorGateway;

public class FinalizarCadastroColaboradorUseCaseImpl
        implements FinalizarCadastroColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;
    private final ColaboradorGateway colaboradorGateway;

    public FinalizarCadastroColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway,
            final ColaboradorGateway colaboradorGateway
    ) {
        this.cadastroGateway = cadastroGateway;
        this.colaboradorGateway = colaboradorGateway;
    }

    @Override
    public RetornoEtapaCadastro finalizarCadastro(
            final RequisicaoFinalizacaoCadastro requisicao
    ) {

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

        cadastro.finalizar();

        Colaborador colaborador =
                colaboradorGateway.salvar(
                        cadastro.getColaborador()
                );

        cadastroGateway.removerPorId(
                cadastro.getId()
        );

        return new RetornoEtapaCadastro(
                colaborador.getId(),
                EtapaCadastro.FINALIZADO
        );
    }
}