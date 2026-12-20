package br.com.devsombrero.dfponto.srv.vinculo.application.usecase;

import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.port.out.vinculo.VinculoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.referencia.ReferenciaValidator;
import br.com.devsombrero.dfponto.srv.vinculo.application.usecase.vinculo.CadastrarVinculoUseCase;
import br.com.devsombrero.dfponto.srv.vinculo.domain.dto.RetornoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoContrato;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.vinculo.domain.event.TipoEventoVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarVinculoUseCaseTest {

    private static final String ID = VinculoFixture.ID;
    private static final String EMP = VinculoFixture.EMPRESA_ID;
    private static final String TRAB = VinculoFixture.TRABALHADOR_ID;

    @Mock
    private VinculoPersistenceOutputPort persistence;

    @Mock
    private ReferenciaValidator referenciaValidator;

    @Mock
    private EventoOutputPort eventoOutputPort;

    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarVinculoUseCase useCase;

    @Test
    void cadastrarDeveSalvarAtivoEPublicarEvento() {
        when(persistence.salvar(any())).thenReturn(VinculoFixture.vinculoSalvo());

        RetornoVinculo retorno = useCase.cadastrar(VinculoFixture.vinculoNovo());

        assertThat(retorno).isEqualTo(VinculoFixture.retornoVinculo());
        verify(persistence).salvar(VinculoFixture.vinculoNovo().comStatus(StatusVinculo.ATIVO));
        verify(referenciaValidator).validarAtiva(TipoReferencia.TRABALHADOR, TRAB);
        verify(referenciaValidator).validarAtiva(TipoReferencia.EMPRESA, EMP);
        verify(referenciaValidator).validarAtiva(TipoReferencia.CARGO, VinculoFixture.CARGO_ID);
        verify(referenciaValidator).validarAtiva(TipoReferencia.DEPARTAMENTO, VinculoFixture.DEPARTAMENTO_ID);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Evento<?>> evento = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(evento.capture());
        assertThat(evento.getValue().tipo()).isEqualTo(TipoEventoVinculo.VINCULO_CRIADO);
        assertThat(evento.getValue().id()).isEqualTo(ID);
    }

    @Test
    void cadastrarNuloDeveLancar400() {
        assertThatThrownBy(() -> useCase.cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class).hasMessage("Vínculo não pode ser nulo");
        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void contratoInvalidoDeveLancar422() {
        Vinculo vinculo = new Vinculo(TRAB, EMP, "c", "d", "m", TipoContrato.EXPERIENCIA,
                VinculoFixture.ADMISSAO, null, BigDecimal.TEN, 2640, null);
        assertThatThrownBy(() -> useCase.cadastrar(vinculo)).isInstanceOf(EntidadeUnprocessableException.class);
        verifyNoInteractions(persistence, referenciaValidator, eventoOutputPort);
    }

    @Test
    void referenciaIndisponivelDeveLancar422() {
        lenient().doThrow(new EntidadeUnprocessableException("Cargo não encontrado ou inativo: cargo-1"))
                .when(referenciaValidator).validarAtiva(TipoReferencia.CARGO, VinculoFixture.CARGO_ID);
        assertThatThrownBy(() -> useCase.cadastrar(VinculoFixture.vinculoNovo()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Cargo não encontrado ou inativo: cargo-1");
        verifyNoInteractions(persistence, eventoOutputPort);
    }

    @Test
    void matriculaDuplicadaDeveLancar422() {
        when(persistence.existeMatricula(EMP, VinculoFixture.MATRICULA, null)).thenReturn(true);
        assertThatThrownBy(() -> useCase.cadastrar(VinculoFixture.vinculoNovo()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um vínculo com a matrícula M0001 nesta empresa");
        verify(persistence, never()).salvar(any());
    }

    @Test
    void vinculoAtivoNaMesmaEmpresaDeveLancar422() {
        when(persistence.existeVinculoAtivo(TRAB, EMP, null)).thenReturn(true);
        assertThatThrownBy(() -> useCase.cadastrar(VinculoFixture.vinculoNovo()))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("O trabalhador já possui um vínculo ATIVO nesta empresa");
        verify(persistence, never()).salvar(any());
    }
}
