package br.com.devsombrero.dfponto.srv.vinculo.adapter.in.messaging;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.in.referencia.SincronizarReferenciaInputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReferenciaKafkaListenerTest {

    @Mock
    private SincronizarReferenciaInputPort port;

    @Mock
    private LoggerOutputPort logger;

    private ReferenciaKafkaListener listener() {
        return new ReferenciaKafkaListener(port, JsonMapper.builder().build(), logger);
    }

    private static String evento(String tipo, String id, String dados) {
        return "{\"tipo\":\"" + tipo + "\",\"id\":\"" + id + "\",\"ocorridoEm\":\"2026-01-10T08:30:00\",\"dados\":" + dados + "}";
    }

    @Test
    void empresaCriadaAtivaDeveAtualizarReplica() {
        listener().consumirEmpresa(evento("EMPRESA_CRIADA", "e1", "{\"razaoSocial\":\"DF\",\"status\":\"ATIVA\"}"));
        verify(port).atualizar(new Referencia(TipoReferencia.EMPRESA, "e1", "DF", true));
    }

    @Test
    void cargoAtualizadoInativoDeveFicarInativo() {
        listener().consumirCargo(evento("CARGO_ATUALIZADO", "c1", "{\"nome\":\"Analista\",\"status\":\"INATIVO\"}"));
        verify(port).atualizar(new Referencia(TipoReferencia.CARGO, "c1", "Analista", false));
    }

    @Test
    void trabalhadorEDepartamentoDevemUsarCampoNome() {
        listener().consumirTrabalhador(evento("TRABALHADOR_CRIADO", "t1", "{\"nome\":\"Ana\",\"status\":\"ATIVO\"}"));
        listener().consumirDepartamento(evento("DEPARTAMENTO_CRIADO", "d1", "{}"));
        verify(port).atualizar(new Referencia(TipoReferencia.TRABALHADOR, "t1", "Ana", true));
        verify(port).atualizar(new Referencia(TipoReferencia.DEPARTAMENTO, "d1", null, false));
    }

    @Test
    void remocoesDevemApagarReplica() {
        listener().consumirEmpresa(evento("EMPRESA_REMOVIDA", "e1", "{}"));
        listener().consumirCargo(evento("CARGO_REMOVIDO", "c1", "{}"));
        verify(port).remover(TipoReferencia.EMPRESA, "e1");
        verify(port).remover(TipoReferencia.CARGO, "c1");
    }

    @Test
    void eventosDesconhecidosSemIdOuInvalidosDevemSerIgnorados() {
        listener().consumirCargo(evento("CARGO_ARQUIVADO", "c1", "{}"));
        listener().consumirCargo("{\"tipo\":\"CARGO_CRIADO\"}");
        listener().consumirCargo("{invalido");
        verifyNoInteractions(port);
        verify(logger).error(eq(ReferenciaKafkaListener.class), any(), any(JacksonException.class));
    }
}
