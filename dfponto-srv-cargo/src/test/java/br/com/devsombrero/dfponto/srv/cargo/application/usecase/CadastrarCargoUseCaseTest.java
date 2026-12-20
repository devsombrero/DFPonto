package br.com.devsombrero.dfponto.srv.cargo.application.usecase;

import br.com.devsombrero.dfponto.srv.cargo.application.port.out.cargo.CargoPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.evento.EventoOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.port.out.logger.LoggerOutputPort;
import br.com.devsombrero.dfponto.srv.cargo.application.usecase.cargo.CadastrarCargoUseCase;
import br.com.devsombrero.dfponto.srv.cargo.domain.dto.RetornoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.Evento;
import br.com.devsombrero.dfponto.srv.cargo.domain.event.TipoEventoCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.RequisicaoInvalidaException;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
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
class CadastrarCargoUseCaseTest {

    @Mock
    private CargoPersistenceOutputPort persistence;
    @Mock
    private EventoOutputPort eventoOutputPort;
    @Mock
    private LoggerOutputPort logger;

    @InjectMocks
    private CadastrarCargoUseCase useCase;

    @Test
    void deveCadastrarCargoComoAtivoEPublicarEvento() {
        Cargo novo = CargoFixture.cargoNovo();
        when(persistence.existePorNome(CargoFixture.NOME)).thenReturn(false);
        when(persistence.salvar(novo.comStatus(StatusCargo.ATIVO))).thenReturn(CargoFixture.cargoSalvo());

        RetornoCargo retorno = useCase.cadastrar(novo);

        assertThat(retorno).isEqualTo(CargoFixture.retornoCargo());
        ArgumentCaptor<Evento<?>> captor = ArgumentCaptor.forClass(Evento.class);
        verify(eventoOutputPort).publicar(captor.capture());
        assertThat(captor.getValue().tipo()).isEqualTo(TipoEventoCargo.CARGO_CRIADO);
        assertThat(captor.getValue().id()).isEqualTo(CargoFixture.ID);
        assertThat(captor.getValue().dados()).isEqualTo(retorno);
        verify(logger).info(CadastrarCargoUseCase.class, "Cargo cadastrado com sucesso");
    }

    @Test
    void deveRecusarCargoNulo() {
        assertThatThrownBy(() -> useCase.cadastrar(null))
                .isInstanceOf(RequisicaoInvalidaException.class)
                .hasMessage("Cargo não pode ser nulo");

        verifyNoInteractions(persistence, eventoOutputPort);
        verify(logger).warn(CadastrarCargoUseCase.class, "Cadastro de cargo recusado: requisição nula");
    }

    @Test
    void deveRecusarNomeDuplicado() {
        Cargo novo = CargoFixture.cargoNovo();
        when(persistence.existePorNome(CargoFixture.NOME)).thenReturn(true);

        assertThatThrownBy(() -> useCase.cadastrar(novo))
                .isInstanceOf(EntidadeUnprocessableException.class)
                .hasMessage("Já existe um cargo cadastrado com o nome: " + CargoFixture.NOME);

        verify(persistence, never()).salvar(any());
        verifyNoInteractions(eventoOutputPort);
    }
}
