package br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoDocument;
import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoMongoRepository;
import br.com.devsombrero.dfponto.srv.departamento.adapter.out.persistence.departamento.DepartamentoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.departamento.domain.enumerator.StatusDepartamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Departamento;
import br.com.devsombrero.dfponto.srv.departamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.departamento.support.DepartamentoFixture;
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
class DepartamentoPersistenceAdapterTest {

    private static final String ID = DepartamentoFixture.ID;

    @Mock
    private DepartamentoMongoRepository repository;

    @InjectMocks
    private DepartamentoPersistenceAdapter adapter;

    private final DepartamentoDocument document = DepartamentoDocument.fromDomain(DepartamentoFixture.departamentoSalvo());

    @Test
    void buscarPaginadoDeveConsultarComPaginacaoEConverter() {
        Pageable pageable = PageRequest.of(1, 2);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Departamento> resultado = adapter.buscarPaginado(2, 1);

        assertThat(resultado.conteudo()).containsExactly(DepartamentoFixture.departamentoSalvo());
        assertThat(resultado.paginaAtual()).isEqualTo(1);
        assertThat(resultado.tamanhoPagina()).isEqualTo(2);
        assertThat(resultado.totalPaginas()).isEqualTo(2);
        assertThat(resultado.totalElementos()).isEqualTo(3L);
    }

    @Test
    void buscarPaginadoPorStatusDeveFiltrar() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findByStatus(StatusDepartamento.ATIVO, pageable))
                .thenReturn(new PageImpl<>(List.of(document), pageable, 1));

        Paginado<Departamento> resultado = adapter.buscarPaginadoPorStatus(StatusDepartamento.ATIVO, 10, 0);

        assertThat(resultado.conteudo()).containsExactly(DepartamentoFixture.departamentoSalvo());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
    }

    @Test
    void buscarPorIdDeveConverterDocumento() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorId(ID)).contains(DepartamentoFixture.departamentoSalvo());
    }

    @Test
    void buscarPorCodigoDeveConverterDocumento() {
        when(repository.findByCodigo("TI01")).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorCodigo("TI01")).contains(DepartamentoFixture.departamentoSalvo());
    }

    @Test
    void existePorCodigoDeveDelegar() {
        when(repository.existsByCodigo("TI01")).thenReturn(true);

        assertThat(adapter.existePorCodigo("TI01")).isTrue();
    }

    @Test
    void existePorCodigoEIdDiferenteDeveDelegar() {
        when(repository.existsByCodigoAndIdNot("TI01", ID)).thenReturn(true);

        assertThat(adapter.existePorCodigoEIdDiferente("TI01", ID)).isTrue();
    }

    @Test
    void salvarDeveConverterEPersistir() {
        Departamento novo = DepartamentoFixture.departamentoNovo();
        when(repository.save(DepartamentoDocument.fromDomain(novo))).thenReturn(document);

        assertThat(adapter.salvar(novo)).isEqualTo(DepartamentoFixture.departamentoSalvo());
    }

    @Test
    void atualizarDeveMesclarEPersistir() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.save(any(DepartamentoDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        Departamento atualizado = adapter.atualizar(ID, new Departamento(null, null, null, "CC-200", null));

        assertThat(atualizado.centroCusto()).isEqualTo("CC-200");
        assertThat(atualizado.nome()).isEqualTo(DepartamentoFixture.NOME);
        ArgumentCaptor<DepartamentoDocument> captor = ArgumentCaptor.forClass(DepartamentoDocument.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void atualizarDeveLancarQuandoNaoEncontrado() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        Departamento alteracao = DepartamentoFixture.departamentoNovo();
        assertThatThrownBy(() -> adapter.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Departamento não encontrado: " + ID);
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
                .hasMessage("Departamento não encontrado: " + ID);
        verify(repository, never()).deleteById(anyString());
    }
}
