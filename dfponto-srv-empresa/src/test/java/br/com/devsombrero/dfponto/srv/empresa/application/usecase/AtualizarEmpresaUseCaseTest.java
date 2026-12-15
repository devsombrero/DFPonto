package br.com.devsombrero.dfponto.srv.empresa.application.usecase;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa.AtualizarEmpresaUseCase;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class AtualizarEmpresaUseCaseTest {

    private static final String ID = EmpresaFixture.ID;

    @Mock
    private EmpresaPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private AtualizarEmpresaUseCase useCase;

    @Test
    void deveAtualizarComCnpjEPublicarEvento() {
        Empresa alteracao = EmpresaFixture.empresaNova();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));
        when(persistence.existePorCnpjEIdDiferente(EmpresaFixture.CNPJ, ID)).thenReturn(false);
        when(persistence.atualizar(ID, alteracao)).thenReturn(EmpresaFixture.empresaSalva());

        RetornoEmpresa retorno = useCase.atualizar(ID, alteracao);

        assertThat(retorno).isEqualTo(EmpresaFixture.retornoEmpresa());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEmpresa.EMPRESA_ATUALIZADA);
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void deveAtualizarSemCnpjSemVerificarDuplicidade() {
        Empresa alteracao = new Empresa("Nova Razão", null, null, null, null, null, null, null);
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));
        when(persistence.atualizar(ID, alteracao)).thenReturn(EmpresaFixture.empresaSalva());

        useCase.atualizar(ID, alteracao);

        verify(persistence, never()).existePorCnpjEIdDiferente(anyString(), anyString());
        verify(eventoOutputPort).publicar(any());
    }

    @Test
    void deveRecusarEmpresaNula() {
        assertThatThrownBy(() -> useCase.atualizar(ID, null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Empresa não pode ser nula");

        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void deveRecusarEmpresaInexistente() {
        Empresa alteracao = EmpresaFixture.empresaNova();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Empresa não encontrada: " + ID);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }

    @Test
    void deveRecusarCnpjDeOutraEmpresa() {
        Empresa alteracao = EmpresaFixture.empresaNova();
        when(persistence.buscarPorId(ID)).thenReturn(Optional.of(EmpresaFixture.empresaSalva()));
        when(persistence.existePorCnpjEIdDiferente(EmpresaFixture.CNPJ, ID)).thenReturn(true);

        assertThatThrownBy(() -> useCase.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe outra empresa cadastrada com o CNPJ: " + EmpresaFixture.CNPJ);

        verify(persistence, never()).atualizar(anyString(), any());
        verifyNoInteractions(eventoOutputPort);
    }
}
