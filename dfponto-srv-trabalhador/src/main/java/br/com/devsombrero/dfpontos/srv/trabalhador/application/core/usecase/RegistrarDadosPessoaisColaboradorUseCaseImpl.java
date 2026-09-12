package br.com.devsombrero.dfpontos.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.input.RegistrarDadosPessoaisColaboradorUseCase;
import br.com.devsombrero.dfpontos.srv.trabalhador.application.port.output.CadastroColaboradorGateway;

public class RegistrarDadosPessoaisColaboradorUseCaseImpl
        implements RegistrarDadosPessoaisColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;

    public RegistrarDadosPessoaisColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway
    ) {
        this.cadastroGateway = cadastroGateway;
    }

    @Override
    public RetornoEtapaCadastro preencherDadosPessoais(
            final RequisicaoDadosPessoais requisicao
    ) {

        if (requisicao == null) {
            throw new IllegalArgumentException(
                    "Requisição de dados pessoais não pode ser nula."
            );
        }

        System.out.println(
                "CADASTRO ID REQUEST = " +
                requisicao.cadastroId()
        );

        CadastroColaborador cadastroColaborador =
                cadastroGateway.buscarPorId(
                        requisicao.cadastroId()
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Não foi encontrado um cadastro com esse cadastroId."
                        )
                );

        Colaborador colaborador =
                cadastroColaborador.getColaborador();

        colaborador.preencherDadosPessoais(
                requisicao.nome(),
                requisicao.nomeSocial(),
                requisicao.cpf(),
                requisicao.rg(),
                requisicao.pisPasep(),
                requisicao.dataNascimento(),
                requisicao.sexo(),
                requisicao.estadoCivil(),
                requisicao.nacionalidade(),
                requisicao.filiacao()
        );

        cadastroColaborador.avancarPara(
                EtapaCadastro.CONTATOS
        );

        cadastroColaborador =
                cadastroGateway.salvar(
                        cadastroColaborador
                );

        return new RetornoEtapaCadastro(
                cadastroColaborador.getId(),
                cadastroColaborador.getEtapaAtual()
        );
    }
}