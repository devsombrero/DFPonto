package br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.RegistrarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.vinculo.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.TipoEventoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.mapper.MarcacaoMapper;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.VinculoReplica;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
public class RegistrarMarcacaoUseCase implements RegistrarMarcacaoInputPort {

    public static final String MENSAGEM_MINUTO_DUPLICADO = "Já existe uma marcação válida neste minuto para o vínculo";

    private final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort;
    private final VinculoReplicaOutputPort vinculoReplicaOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public RegistrarMarcacaoUseCase(
            final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort,
            final VinculoReplicaOutputPort vinculoReplicaOutputPort,
            final EventoOutputPort eventoOutputPort,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.marcacaoPersistenceOutputPort = marcacaoPersistenceOutputPort;
        this.vinculoReplicaOutputPort = vinculoReplicaOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.clock = clock;
        this.logger = logger;
    }

    @Override
    public RetornoMarcacao registrar(Marcacao requisicao) {
        logger.info(getClass(), "Iniciando registro de marcação");
        if (requisicao == null) {
            logger.warn(getClass(), "Registro de marcação recusado: requisição nula");
            throw new RequisicaoInvalidaException("Marcação não pode ser nula");
        }
        requisicao.validarRegistro(LocalDateTime.now(clock));
        Marcacao marcacao = requisicao.normalizada();
        VinculoReplica vinculo = vinculoReplicaOutputPort.buscar(marcacao.vinculoId())
                .filter(VinculoReplica::ativo)
                .orElseThrow(() -> new EntidadeUnprocessableException(
                        "Vínculo não encontrado ou inativo: " + marcacao.vinculoId()
                ));
        if (vinculo.dataAdmissao() != null && marcacao.dataHora().toLocalDate().isBefore(vinculo.dataAdmissao())) {
            throw new EntidadeUnprocessableException("A marcação não pode ser anterior à admissão do vínculo");
        }
        if (marcacaoPersistenceOutputPort.existeValidaNoMinuto(marcacao.vinculoId(), marcacao.dataHora())) {
            throw new EntidadeUnprocessableException(MENSAGEM_MINUTO_DUPLICADO);
        }
        long proximoNsr = marcacaoPersistenceOutputPort.ultimoNsr(marcacao.vinculoId()) + 1;
        RetornoMarcacao retorno = MarcacaoMapper.toResponse(
                marcacaoPersistenceOutputPort.salvar(marcacao.registrada(proximoNsr))
        );
        eventoOutputPort.publicar(Evento.de(TipoEventoMarcacao.MARCACAO_REGISTRADA, retorno.id(), retorno));
        logger.info(getClass(), "Marcação registrada com sucesso: " + retorno.id());
        return retorno;
    }
}
