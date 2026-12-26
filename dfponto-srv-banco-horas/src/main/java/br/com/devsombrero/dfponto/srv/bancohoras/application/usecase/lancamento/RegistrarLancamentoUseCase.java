package br.com.devsombrero.dfponto.srv.bancohoras.application.usecase.lancamento;

import br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.lancamento.RegistrarLancamentoInputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.lancamento.LancamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.application.port.out.replica.VinculoReplicaOutputPort;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.dto.RetornoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.enumerator.TipoLancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.event.TipoEventoBancoHoras;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.mapper.LancamentoMapper;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.VinculoReplica;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class RegistrarLancamentoUseCase implements RegistrarLancamentoInputPort {

    private final LancamentoPersistenceOutputPort persistence;
    private final VinculoReplicaOutputPort vinculos;
    private final EventoOutputPort eventoOutputPort;
    private final Clock clock;
    private final LoggerOutputPort logger;

    public RegistrarLancamentoUseCase(
            final LancamentoPersistenceOutputPort persistence,
            final VinculoReplicaOutputPort vinculos,
            final EventoOutputPort eventoOutputPort,
            final Clock clock,
            final LoggerOutputPort logger
    ) {
        this.persistence = persistence;
        this.vinculos = vinculos;
        this.eventoOutputPort = eventoOutputPort;
        this.clock = clock;
        this.logger = logger;
    }

    @Override
    public RetornoLancamento registrar(
            String vinculoId,
            LocalDate data,
            TipoLancamento tipo,
            Integer minutos,
            String justificativa
    ) {
        logger.info(getClass(), "Iniciando lançamento manual no banco de horas do vínculo " + vinculoId);
        if (vinculoId == null || vinculoId.isBlank() || data == null || tipo == null || minutos == null
                || justificativa == null || justificativa.isBlank()) {
            throw new RequisicaoInvalidaException("Vínculo, data, tipo, minutos e justificativa são obrigatórios");
        }
        if (!tipo.manual()) {
            throw new EntidadeUnprocessableException("Lançamentos manuais devem ser AJUSTE, COMPENSACAO ou PAGAMENTO");
        }
        if (minutos == 0 || (tipo.consomeSaldo() && minutos < 0)) {
            throw new RequisicaoInvalidaException(tipo.consomeSaldo()
                    ? "Minutos de " + tipo + " devem ser positivos"
                    : "Minutos do ajuste não podem ser zero");
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        if (data.isAfter(agora.toLocalDate())) {
            throw new EntidadeUnprocessableException("A data do lançamento não pode ser futura");
        }
        vinculos.buscar(vinculoId)
                .filter(VinculoReplica::ativo)
                .orElseThrow(() -> new EntidadeUnprocessableException("Vínculo não encontrado ou inativo: " + vinculoId));
        if (tipo.consomeSaldo()) {
            long saldo = persistence.saldo(vinculoId);
            if (minutos > saldo) {
                throw new EntidadeUnprocessableException(
                        "Saldo insuficiente: " + Math.max(saldo, 0) + " minutos disponíveis");
            }
        }
        RetornoLancamento retorno = LancamentoMapper.toResponse(
                persistence.salvar(Lancamento.manual(vinculoId, data, tipo, minutos, justificativa, agora))
        );
        eventoOutputPort.publicar(Evento.de(TipoEventoBancoHoras.LANCAMENTO_REGISTRADO, retorno.id(), retorno));
        logger.info(getClass(), "Lançamento registrado com sucesso: " + retorno.id());
        return retorno;
    }
}
