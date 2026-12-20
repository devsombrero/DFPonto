package br.com.devsombrero.dfponto.srv.departamento.application.usecase;

import br.com.devsombrero.dfponto.srv.departamento.application.port.out.departamento.DepartamentoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.departamento.application.usecase.departamento.CadastrarDepartamentoUseCase;
import br.com.devsombrero.dfponto.srv.departamento.domain.dto.RetornoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.departamento.domain.event.TipoEventoDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarDepartamentoUseCaseTest {

    @Mock
    private DepartamentoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarDepartamentoUseCase useCase;

    @Test
    void deveCadastrarDepartamentoComoAtivoEPublicarEvento() {
        Departamento novo = DepartamentoFixture.departamentoNovo();
        when(persistence.existePorCodigo(DepartamentoFixture.CODIGO)).thenReturn(false);
        when(persistence.salvar(novo.comStatus(StatusDepartamento.ATIVO))).thenReturn(DepartamentoFixture.departamentoSalvo());

        RetornoDepartamento retorno = useCase.cadastrar(novo);

        assertThat(retorno).isEqualTo(DepartamentoFixture.retornoDepartamento());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoDepartamento.DEPARTAMENTO_CRIADO);
        assertThat(captor.getValue().id()).isEqualTo(DepartamentoFixture.ID);
        assertThat(captor.getValue().dados()).isEqualTo(retorno);
        verify(logger).info(CadastrarDepartamentoUseCase.class, "Departamento cadastrado com sucesso");
    }

    @Test
    void deveRecusarDepartamentoNulo() {
        assertThatThrownBy(() -> useCase.cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Departamento não pode ser nulo");

        verifyNoInteractions(persistence, eventoOutputPort);
        verify(logger).warn(CadastrarDepartamentoUseCase.class, "Cadastro de departamento recusado: requisição nula");
    }

    @Test
    void deveRecusarCodigoDuplicado() {
        Departamento novo = DepartamentoFixture.departamentoNovo();
        when(persistence.existePorCodigo(DepartamentoFixture.CODIGO)).thenReturn(true);

        assertThatThrownBy(() -> useCase.cadastrar(novo))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um departamento cadastrado com o código: " + DepartamentoFixture.CODIGO);

        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
