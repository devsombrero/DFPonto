package br.com.devsombrero.dfponto.srv.trabalhador.application.core.usecase;

import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.request.RequisicaoAtualizacaoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.dto.response.RetornoColaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.event.TipoEventoTrabalhador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.mapper.RetornoColaboradorMapper;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.model.Colaborador;
import br.com.devsombrero.dfponto.srv.trabalhador.application.core.domain.vo.Cpf;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.input.AtualizarColaboradorUseCase;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.ColaboradorGateway;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.trabalhador.application.port.output.LoggerOutputPort;

public class AtualizarColaboradorUseCaseImpl implements AtualizarColaboradorUseCase {

    private final ColaboradorGateway colaboradorGateway;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarColaboradorUseCaseImpl(
            final ColaboradorGateway colaboradorGateway,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.colaboradorGateway = colaboradorGateway;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoColaborador atualizar(final String id, final RequisicaoAtualizacaoColaborador requisicao) {
        if (requisicao == null) {
            throw new RequisicaoInvalidaException("Requisição de atualização não pode ser nula");
        }

        logger.info(getClass(), "Iniciando atualização do colaborador: " + id);

        colaboradorGateway.buscarPorId(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Colaborador não encontrado: " + id));

        Colaborador alteracao = new Colaborador();
        alteracao.setId(id);
        alteracao.setNome(requisicao.nome());
        alteracao.setNomeSocial(requisicao.nomeSocial());
        alteracao.setCpf(cpfValidado(id, requisicao.cpf()));
        alteracao.setRg(requisicao.rg());
        alteracao.setPisPasep(requisicao.pisPasep() != null && requisicao.pisPasep().informado()
                ? requisicao.pisPasep().validado()
                : null);
        alteracao.setDataNascimento(requisicao.dataNascimento());
        alteracao.setSexo(requisicao.sexo());
        alteracao.setEstadoCivil(requisicao.estadoCivil());
        alteracao.setNacionalidade(requisicao.nacionalidade());
        alteracao.setFiliacao(requisicao.filiacao());
        alteracao.setContatos(requisicao.contatos());
        alteracao.setEndereco(requisicao.endereco());
        alteracao.setDocumentos(requisicao.documentos());
        alteracao.setFotoPerfil(requisicao.fotoPerfil());
        alteracao.setStatus(requisicao.status());

        RetornoColaborador atualizado = RetornoColaboradorMapper.toResponse(
                colaboradorGateway.atualizar(alteracao)
        );

        eventoOutputPort.publicar(
                Evento.de(TipoEventoTrabalhador.TRABALHADOR_ATUALIZADO, atualizado.id(), atualizado)
        );

        logger.info(getClass(), "Colaborador atualizado: " + id);

        return atualizado;
    }

    private Cpf cpfValidado(final String id, final Cpf cpf) {
        if (cpf == null || cpf.getCpf() == null || cpf.getCpf().isBlank()) {
            return null;
        }
        Cpf validado = cpf.validado();
        if (colaboradorGateway.existePorCpfEIdDiferente(validado.getCpf(), id)) {
            throw new EntidadeUnprocessableException(
                    "Já existe outro colaborador cadastrado com o CPF: " + validado.getCpf()
            );
        }
        return validado;
    }
}
