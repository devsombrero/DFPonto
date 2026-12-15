package br.com.devsombrero.dfponto.srv.empresa.application.usecase;

import br.com.devsombrero.dfponto.srv.empresa.application.port.out.empresa.EmpresaPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.empresa.application.usecase.empresa.CadastrarEmpresaUseCase;
import br.com.devsombrero.dfponto.srv.empresa.domain.dto.RetornoEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.enumerator.StatusEmpresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.empresa.domain.event.TipoEventoEmpresa;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarEmpresaUseCaseTest {

    @Mock
    private EmpresaPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarEmpresaUseCase useCase;

    @Test
    void deveCadastrarEmpresaComoAtivaEPublicarEvento() {
        Empresa nova = EmpresaFixture.empresaNova();
        when(persistence.existePorCnpj(EmpresaFixture.CNPJ)).thenReturn(false);
        when(persistence.salvar(nova.comStatus(StatusEmpresa.ATIVA))).thenReturn(EmpresaFixture.empresaSalva());

        RetornoEmpresa retorno = useCase.cadastrar(nova);

        assertThat(retorno).isEqualTo(EmpresaFixture.retornoEmpresa());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoEmpresa.EMPRESA_CRIADA);
        assertThat(captor.getValue().id()).isEqualTo(EmpresaFixture.ID);
        assertThat(captor.getValue().dados()).isEqualTo(retorno);
        verify(logger).info(CadastrarEmpresaUseCase.class, "Empresa cadastrada com sucesso");
    }

    @Test
    void deveRecusarEmpresaNula() {
        assertThatThrownBy(() -> useCase.cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Empresa não pode ser nula");

        verifyNoInteractions(persistence, eventoOutputPort);
        verify(logger).warn(CadastrarEmpresaUseCase.class, "Cadastro de empresa recusado: requisição nula");
    }

    @Test
    void deveRecusarCnpjDuplicado() {
        Empresa nova = EmpresaFixture.empresaNova();
        when(persistence.existePorCnpj(EmpresaFixture.CNPJ)).thenReturn(true);

        assertThatThrownBy(() -> useCase.cadastrar(nova))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe uma empresa cadastrada com o CNPJ: " + EmpresaFixture.CNPJ);

        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
