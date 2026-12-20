package br.com.devsombrero.dfponto.srv.departamento.application.usecase;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento.AtualizarDepartamentoUseCase;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarDepartamentoUseCaseTest {

    private static final String ID = DepartamentoFixture.ID;

    @Mock
    private DepartamentoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarDepartamentoUseCase useCase;

    @Test
    void deveAtualizarComCodigoEPublicarEvento() {
        Departamento alteracao = DepartamentoFixture.departamentoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));
        when(persistence.existePorCodigoEIdDiferente(DepartamentoFixture.CODIGO, ID)).thenReturn(false);
        when(persistence.atualizar(ID, alteracao)).thenReturn(DepartamentoFixture.departamentoSalvo());

        RetornoDepartamento retorno = useCase.atualizar(ID, alteracao);

        assertThat(retorno).isEqualTo(DepartamentoFixture.retornoDepartamento());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoDepartamento.DEPARTAMENTO_ATUALIZADO);
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void deveAtualizarSemCodigoSemVerificarDuplicidade(String codigo) {
        Departamento alteracao = new Departamento(null, codigo, null, "CC-200", null);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));
        when(persistence.atualizar(ID, alteracao)).thenReturn(DepartamentoFixture.departamentoSalvo());

        useCase.atualizar(ID, alteracao);

        verify(persistence, never()).existePorCodigoEIdDiferente(anyString(), anyString());
        verify(eventoOutputPort).publicar(any());
    }

    @Test
    void deveRecusarDepartamentoNulo() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Departamento não pode ser nulo");

        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void deveRecusarDepartamentoInexistente() {
        Departamento alteracao = DepartamentoFixture.departamentoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Departamento não encontrado: " + ID);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void deveRecusarCodigoDeOutroDepartamento() {
        Departamento alteracao = DepartamentoFixture.departamentoNovo();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(DepartamentoFixture.departamentoSalvo()));
        when(persistence.existePorCodigoEIdDiferente(DepartamentoFixture.CODIGO, ID)).thenReturn(true);

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe outro departamento cadastrado com o código: " + DepartamentoFixture.CODIGO);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }
}
