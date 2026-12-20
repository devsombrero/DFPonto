package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoDadosPessoais;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.PisPasep;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.RegistrarDadosPessoaisColaboradorUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;

public class RegistrarDadosPessoaisColaboradorUseCaseImpl
        implements RegistrarDadosPessoaisColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;
    private final ColaboradorGateway colaboradorGateway;

    public RegistrarDadosPessoaisColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway,
            final ColaboradorGateway colaboradorGateway
    ) {
        this.cadastroGateway = cadastroGateway;
        this.colaboradorGateway = colaboradorGateway;
    }

    @Override
    public RetornoEtapaCadastro preencherDadosPessoais(
            final RequisicaoDadosPessoais requisicao
    ) {
        if (requisicao == null) {
            throw new RequisicaoInvalidaException(
                    "Requisição de dados pessoais não pode ser nula."
            );
        }

        if (requisicao.cpf() == null) {
            throw new RequisicaoInvalidaException("CPF é obrigatório");
        }

        Cpf cpf = requisicao.cpf().validado();
        PisPasep pisPasep = requisicao.pisPasep() != null && requisicao.pisPasep().informado()
                ? requisicao.pisPasep().validado()
                : null;

        CadastroColaborador cadastroColaborador =
                cadastroGateway.buscarPorId(
                        requisicao.cadastroId()
                ).orElseThrow(
                        () -> new EntidadeNotFoundException(
                                "Não foi encontrado um cadastro com esse cadastroId: " + requisicao.cadastroId()
                        )
                );

        if (colaboradorGateway.existePorCpf(cpf.getCpf())) {
            throw new EntidadeUnprocessableException(
                    "Já existe um colaborador cadastrado com o CPF: " + cpf.getCpf()
            );
        }

        cadastroColaborador.setTenantId(requisicao.tenantId());

        Colaborador colaborador =
                cadastroColaborador.getColaborador();

        colaborador.setTenantId(requisicao.tenantId());
        colaborador.preencherDadosPessoais(
                requisicao.nome(),
                requisicao.nomeSocial(),
                cpf,
                requisicao.rg(),
                pisPasep,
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
