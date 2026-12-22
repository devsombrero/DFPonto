package br.com.devsombrero.dfponto.srv.marcacao.application.usecase.marcacao;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.DesconsiderarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.out.marcacao.MarcacaoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.marcacao.domain.event.TipoEventoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.mapper.MarcacaoMapper;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import org.springframework.stereotype.Component;

@Component
public class DesconsiderarMarcacaoUseCase implements DesconsiderarMarcacaoInputPort {

    private final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort;
    private final EventoOutputPort eventoOutputPort;
    private final LoggerOutputPort logger;

    public DesconsiderarMarcacaoUseCase(
            final MarcacaoPersistenceOutputPort marcacaoPersistenceOutputPort,
            final EventoOutputPort eventoOutputPort,
            final LoggerOutputPort logger
    ) {
        this.marcacaoPersistenceOutputPort = marcacaoPersistenceOutputPort;
        this.eventoOutputPort = eventoOutputPort;
        this.logger = logger;
    }

    @Override
    public RetornoMarcacao desconsiderar(String id, String justificativa) {
        logger.info(getClass(), "Iniciando desconsideração da marcação: " + id);
        Marcacao marcacao = marcacaoPersistenceOutputPort.buscarPorId(id)
                .orElseThrow(() -> new EntidadeNotFoundException("Marcação não encontrada: " + id))
                .desconsiderada(justificativa);
        RetornoMarcacao retorno = MarcacaoMapper.toResponse(marcacaoPersistenceOutputPort.desconsiderar(id, marcacao));
        eventoOutputPort.publicar(Evento.de(TipoEventoMarcacao.MARCACAO_DESCONSIDERADA, retorno.id(), retorno));
        logger.info(getClass(), "Marcação desconsiderada com sucesso: " + id);
        return retorno;
    }
}
