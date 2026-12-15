package br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.AtualizarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.empresa.domain.mapper.EmpresaMapper;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import org.springframework.stereotype.Component;

@Component
public class AtualizarEmpresaUseCase implements AtualizarEmpresaInputPort {

    private final EmpresaPersistenceOutputPort empresaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public AtualizarEmpresaUseCase(
            final EmpresaPersistenceOutputPort empresaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.empresaPersistenceOutputPort = empresaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEmpresa atualizar(String id, Empresa empresa) {

        logger.info(getClass(), "Iniciando atualização da empresa: " + id);

        if (empresa == null) {
            logger.warn(getClass(), "Atualização de empresa recusada: requisição nula");

            throw new RequisicaoInvalidaException("Empresa não pode ser nula");
        }

        if (empresaPersistenceOutputPort.buscarPorId(id).isEmpty()) {
            logger.warn(getClass(), "Atualização recusada: empresa não encontrada: " + id);

            throw new EntidadeNotFoundException("Empresa não encontrada: " + id);
        }

        if (empresa.cnpj() != null
                && empresaPersistenceOutputPort.existePorCnpjEIdDiferente(empresa.cnpj(), id)) {
            logger.warn(getClass(), "Atualização recusada: CNPJ pertence a outra empresa");

            throw new EntidadeUnprocessableException(
                    "Já existe outra empresa cadastrada com o CNPJ: " + empresa.cnpj()
            );
        }

        RetornoEmpresa retorno = EmpresaMapper.toResponse(
                empresaPersistenceOutputPort.atualizar(id, empresa)
        );

        eventoOutputPort.publicar(
                Evento.de(TipoEventoEmpresa.EMPRESA_ATUALIZADA, retorno.id(), retorno)
        );

        logger.info(getClass(), "Empresa atualizada com sucesso: " + id);

        return retorno;
    }
}
