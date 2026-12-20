package br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.AtualizarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.mapper.CargoMapper;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import org.springframework.stereotype.Component;

@Component
public class AtualizarCargoUseCase implements AtualizarCargoInputPort {

    private final CargoPersistenceOutputPort cargoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarCargoUseCase(
            final CargoPersistenceOutputPort cargoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cargoPersistenceOutputPort = cargoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoCargo atualizar(String id, Cargo cargo) {

        logger.info(getClass(), "Iniciando atualização do cargo: " + id);

        if (cargo == null) {
            logger.warn(getClass(), "Atualização de cargo recusada: requisição nula");

            throw new RequisicaoInvalidaException("Cargo não pode ser nulo");
        }

        if (cargoPersistenceOutputPort.buscarPorId(id).isEmpty()) {
            logger.warn(getClass(), "Atualização recusada: cargo não encontrado: " + id);

            throw new EntidadeNotFoundException("Cargo não encontrado: " + id);
        }

        if (cargo.nome() != null && !cargo.nome().isBlank()
                && cargoPersistenceOutputPort.existePorNomeEIdDiferente(cargo.nome(), id)) {
            logger.warn(getClass(), "Atualização recusada: nome pertence a outro cargo");

            throw new EntidadeUnprocessableException(
                    "Já existe outro cargo cadastrado com o nome: " + cargo.nome()
            );
        }

        RetornoCargo retorno = CargoMapper.toResponse(
                cargoPersistenceOutputPort.atualizar(id, cargo)
        );

        eventoOutputPort.publicar(
                Evento.de(TipoEventoCargo.CARGO_ATUALIZADO, retorno.id(), retorno)
        );

        logger.info(getClass(), "Cargo atualizado com sucesso: " + id);

        return retorno;
    }
}
