package br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa;

import br.com.devsombrero.dfponto.srv.empresa.application.port.in.empresa.CadastrarEmpresaInputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.empresa.domain.mapper.EmpresaMapper;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import org.springframework.stereotype.Component;

@Component
public class CadastrarEmpresaUseCase implements CadastrarEmpresaInputPort {

    private final EmpresaPersistenceOutputPort empresaPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public CadastrarEmpresaUseCase(
            final EmpresaPersistenceOutputPort empresaPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.empresaPersistenceOutputPort = empresaPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoEmpresa cadastrar(Empresa empresa) {

        logger.info(getClass(), "Iniciando cadastro de empresa");

        if (empresa == null) {
            logger.warn(getClass(), "Cadastro de empresa recusado: requisição nula");

            throw new RequisicaoInvalidaException("Empresa não pode ser nula");
        }

        if (empresaPersistenceOutputPort.existePorCnpj(empresa.cnpj())) {
            logger.warn(getClass(), "Cadastro de empresa recusado: CNPJ já cadastrado");

            throw new EntidadeUnprocessableException(
                    "Já existe uma empresa cadastrada com o CNPJ: " + empresa.cnpj()
            );
        }

        Empresa empresaSalva = empresaPersistenceOutputPort.salvar(
                empresa.comStatus(StatusEmpresa.ATIVA)
        );

        RetornoEmpresa retorno = EmpresaMapper.toResponse(empresaSalva);

        eventoOutputPort.publicar(
                Evento.de(TipoEventoEmpresa.EMPRESA_CRIADA, retorno.id(), retorno)
        );

        logger.info(getClass(), "Empresa cadastrada com sucesso");

        return retorno;
    }
}
