package br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo.CargoDocument;
import br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo.CargoMongoRepository;
import br.com.devsombrero.dfponto.srv.cargo.adapter.out.persistence.cargo.CargoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.cargo.domain.enumerator.StatusCargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Cargo;
import br.com.devsombrero.dfponto.srv.cargo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.cargo.support.CargoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CargoPersistenceAdapterTest {

    private static final String ID = CargoFixture.ID;

    @Mock
    private CargoMongoRepository repository;

    @InjectMocks
    private CargoPersistenceAdapter adapter;

    private final CargoDocument document = CargoDocument.fromDomain(CargoFixture.cargoSalvo());

    @Test
    void buscarPaginadoDeveConsultarComPaginacaoEConverter() {
        Pageable pageable = PageRequest.of(1, 2);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Cargo> resultado = adapter.buscarPaginado(2, 1);

        assertThat(resultado.conteudo()).containsExactly(CargoFixture.cargoSalvo());
        assertThat(resultado.paginaAtual()).isEqualTo(1);
        assertThat(resultado.tamanhoPagina()).isEqualTo(2);
        assertThat(resultado.totalPaginas()).isEqualTo(2);
        assertThat(resultado.totalElementos()).isEqualTo(3L);
    }

    @Test
    void buscarPaginadoPorStatusDeveFiltrar() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findByStatus(StatusCargo.ATIVO, pageable))
                .thenReturn(new PageImpl<>(List.of(document), pageable, 1));

        Paginado<Cargo> resultado = adapter.buscarPaginadoPorStatus(StatusCargo.ATIVO, 10, 0);

        assertThat(resultado.conteudo()).containsExactly(CargoFixture.cargoSalvo());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
    }

    @Test
    void buscarPorIdDeveConverterDocumento() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorId(ID)).contains(CargoFixture.cargoSalvo());
    }

    @Test
    void existePorNomeDeveConsultarNomeNormalizado() {
        when(repository.existsByNomeNormalizado("analista de sistemas")).thenReturn(true);

        assertThat(adapter.existePorNome(" ANALISTA de Sistemas")).isTrue();
    }

    @Test
    void existePorNomeEIdDiferenteDeveConsultarNomeNormalizado() {
        when(repository.existsByNomeNormalizadoAndIdNot("analista de sistemas", ID)).thenReturn(true);

        assertThat(adapter.existePorNomeEIdDiferente("Analista de Sistemas", ID)).isTrue();
    }

    @Test
    void salvarDeveConverterEPersistir() {
        Cargo novo = CargoFixture.cargoNovo();
        when(repository.save(CargoDocument.fromDomain(novo))).thenReturn(document);

        assertThat(adapter.salvar(novo)).isEqualTo(CargoFixture.cargoSalvo());
    }

    @Test
    void atualizarDeveMesclarEPersistir() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.save(any(CargoDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        Cargo atualizado = adapter.atualizar(ID, new Cargo(null, null, null, "Sênior", null));

        assertThat(atualizado.nivel()).isEqualTo("Sênior");
        assertThat(atualizado.nome()).isEqualTo(CargoFixture.NOME);
        ArgumentCaptor<CargoDocument> captor = ArgumentCaptor.forClass(CargoDocument.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void atualizarDeveLancarQuandoNaoEncontrado() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        Cargo alteracao = CargoFixture.cargoNovo();
        assertThatThrownBy(() -> adapter.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cargo não encontrado: " + ID);
        verify(repository, never()).save(any());
    }

    @Test
    void deletarDeveRemoverQuandoExiste() {
        when(repository.existsById(ID)).thenReturn(true);

        adapter.deletar(ID);

        verify(repository).deleteById(ID);
    }

    @Test
    void deletarDeveLancarQuandoNaoExiste() {
        when(repository.existsById(ID)).thenReturn(false);

        assertThatThrownBy(() -> adapter.deletar(ID))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Cargo não encontrado: " + ID);
        verify(repository, never()).deleteById(anyString());
    }
}
