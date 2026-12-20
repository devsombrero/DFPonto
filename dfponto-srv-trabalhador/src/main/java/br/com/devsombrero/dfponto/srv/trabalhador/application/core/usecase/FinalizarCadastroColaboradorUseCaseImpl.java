package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoFinalizacaoCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoEtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.EtapaCadastro;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.enums.Status;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.TipoEventoTrabalhador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.CadastroColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.FinalizarCadastroColaboradorUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.CadastroColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;

public class FinalizarCadastroColaboradorUseCaseImpl
        implements FinalizarCadastroColaboradorUseCase {

    private final CadastroColaboradorGateway cadastroGateway;
    private final ColaboradorGateway colaboradorGateway;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public FinalizarCadastroColaboradorUseCaseImpl(
            final CadastroColaboradorGateway cadastroGateway,
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cadastroGateway = cadastroGateway;
        this.colaboradorGateway = colaboradorGateway;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEtapaCadastro finalizarCadastro(
            final RequisicaoFinalizacaoCadastro requisicao
    ) {
        if (requisicao == null) {
            throw new RequisicaoInvalidaException(
                    "Requisição de finalização não pode ser nula"
            );
        }

        logger.info(getClass(), "Finalizando cadastro: " + requisicao.cadastroId());

        CadastroColaborador cadastro =
                cadastroGateway.buscarPorId(
                        requisicao.cadastroId()
                ).orElseThrow(
                        () -> new EntidadeNotFoundException(
                                "Não foi encontrado um cadastro com esse cadastroId: " + requisicao.cadastroId()
                        )
                );

        Colaborador pendente = cadastro.getColaborador();

        if (pendente.getNome() == null || pendente.getCpf() == null) {
            throw new EntidadeUnprocessableException(
                    "Os dados pessoais devem ser registrados antes da finalização do cadastro"
            );
        }

        pendente.setCpf(pendente.getCpf().validado());
        if (pendente.getPisPasep() != null && pendente.getPisPasep().informado()) {
            pendente.setPisPasep(pendente.getPisPasep().validado());
        }

        if (colaboradorGateway.existePorCpf(pendente.getCpf().getCpf())) {
            throw new EntidadeUnprocessableException(
                    "Já existe um colaborador cadastrado com o CPF: " + pendente.getCpf().getCpf()
            );
        }

        pendente.setFotoPerfil(requisicao.urlFoto());
        pendente.setStatus(Status.ATIVO);

        cadastro.finalizar();

        Colaborador colaborador =
                colaboradorGateway.salvar(pendente);

        cadastroGateway.removerPorId(
                cadastro.getId()
        );

        eventoOutputPort.publicar(
                Evento.de(
                        TipoEventoTrabalhador.TRABALHADOR_CRIADO,
                        colaborador.getId(),
                        RetornoColaboradorMapper.toResponse(colaborador)
                )
        );

        logger.info(getClass(), "Colaborador ativado: " + colaborador.getId());

        return new RetornoEtapaCadastro(
                colaborador.getId(),
                EtapaCadastro.FINALIZADO
        );
    }
}
