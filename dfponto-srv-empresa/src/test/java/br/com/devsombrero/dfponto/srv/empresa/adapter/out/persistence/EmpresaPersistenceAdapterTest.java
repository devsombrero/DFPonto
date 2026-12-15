package br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaDocument;
import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaMongoRepository;
import br.com.devsombrero.dfponto.srv.empresa.adapter.out.persistence.empresa.EmpresaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.empresa.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Empresa;
import br.com.devsombrero.dfponto.srv.empresa.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.empresa.support.EmpresaFixture;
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
class EmpresaPersistenceAdapterTest {

    private static final String ID = EmpresaFixture.ID;
    private static final String CNPJ = EmpresaFixture.CNPJ;

    @Mock
    private EmpresaMongoRepository repository;

    @InjectMocks
    private EmpresaPersistenceAdapter adapter;

    private final EmpresaDocument document = EmpresaDocument.fromDomain(EmpresaFixture.empresaSalva());

    @Test
    void buscarPaginadoDeveConsultarComPaginacaoEConverter() {
        Pageable pageable = PageRequest.of(1, 2);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Empresa> resultado = adapter.buscarPaginado(2, 1);

        assertThat(resultado.conteudo()).containsExactly(EmpresaFixture.empresaSalva());
        assertThat(resultado.paginaAtual()).isEqualTo(1);
        assertThat(resultado.tamanhoPagina()).isEqualTo(2);
        assertThat(resultado.totalPaginas()).isEqualTo(2);
        assertThat(resultado.totalElementos()).isEqualTo(3L);
    }

    @Test
    void buscarPorIdDeveConverterDocumento() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorId(ID)).contains(EmpresaFixture.empresaSalva());
    }

    @Test
    void buscarPorCnpjDeveConverterDocumento() {
        when(repository.findByCnpj(CNPJ)).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorCnpj(CNPJ)).contains(EmpresaFixture.empresaSalva());
    }

    @Test
    void existePorCnpjDeveDelegar() {
        when(repository.existsByCnpj(CNPJ)).thenReturn(true);

        assertThat(adapter.existePorCnpj(CNPJ)).isTrue();
    }

    @Test
    void existePorCnpjEIdDiferenteDeveDelegar() {
        when(repository.existsByCnpjAndIdNot(CNPJ, ID)).thenReturn(true);

        assertThat(adapter.existePorCnpjEIdDiferente(CNPJ, ID)).isTrue();
    }

    @Test
    void salvarDeveConverterEPersistir() {
        Empresa nova = EmpresaFixture.empresaNova();
        when(repository.save(EmpresaDocument.fromDomain(nova))).thenReturn(document);

        assertThat(adapter.salvar(nova)).isEqualTo(EmpresaFixture.empresaSalva());
    }

    @Test
    void atualizarDeveMesclarEPersistir() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.save(any(EmpresaDocument.class))).thenAnswer(inv -> inv.getArgument(0));

        Empresa alteracao = new Empresa("Nova Razão", null, null, null, null, null, null, null);
        Empresa atualizada = adapter.atualizar(ID, alteracao);

        assertThat(atualizada.razaoSocial()).isEqualTo("Nova Razão");
        assertThat(atualizada.cnpj()).isEqualTo(CNPJ);
        ArgumentCaptor<EmpresaDocument> captor = ArgumentCaptor.forClass(EmpresaDocument.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(ID);
    }

    @Test
    void atualizarDeveLancarQuandoNaoEncontrada() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        Empresa alteracao = EmpresaFixture.empresaNova();
        assertThatThrownBy(() -> adapter.atualizar(ID, alteracao))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Empresa não encontrada: " + ID);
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
                .hasMessage("Empresa não encontrada: " + ID);
        verify(repository, never()).deleteById(anyString());
    }
}
