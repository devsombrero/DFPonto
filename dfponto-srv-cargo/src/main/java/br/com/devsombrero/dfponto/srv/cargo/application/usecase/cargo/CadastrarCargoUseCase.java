package br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo;

import br.com.devsombrero.dfponto.srv.cargo.application.port.in.cargo.CadastrarCargoInputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.mapper.CargoMapper;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import org.springframework.stereotype.Component;

@Component
public class CadastrarCargoUseCase implements CadastrarCargoInputPort {

    private final CargoPersistenceOutputPort cargoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarCargoUseCase(
            final CargoPersistenceOutputPort cargoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.cargoPersistenceOutputPort = cargoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoCargo cadastrar(Cargo cargo) {

        logger.info(getClass(), "Iniciando cadastro de cargo");

        if (cargo == null) {
            logger.warn(getClass(), "Cadastro de cargo recusado: requisição nula");

            throw new RequisicaoInvalidaException("Cargo não pode ser nulo");
        }

        if (cargoPersistenceOutputPort.existePorNome(cargo.nome())) {
            logger.warn(getClass(), "Cadastro de cargo recusado: nome já cadastrado");

            throw new EntidadeUnprocessableException(
                    "Já existe um cargo cadastrado com o nome: " + cargo.nome()
            );
        }

        Cargo cargoSalvo = cargoPersistenceOutputPort.salvar(cargo.comStatus(StatusCargo.ATIVO));

        RetornoCargo retorno = CargoMapper.toResponse(cargoSalvo);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoCargo.CARGO_CRIADO, retorno.id(), retorno)
        );

        logger.info(getClass(), "Cargo cadastrado com sucesso");

        return retorno;
    }
}
