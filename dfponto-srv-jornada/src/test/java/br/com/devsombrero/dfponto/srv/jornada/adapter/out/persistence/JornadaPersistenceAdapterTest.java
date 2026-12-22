package br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaDocument;
import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaMongoRepository;
import br.com.devsombrero.dfponto.srv.jornada.adapter.out.persistence.jornada.JornadaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.jornada.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Jornada;
import br.com.devsombrero.dfponto.srv.jornada.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.jornada.support.JornadaFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JornadaPersistenceAdapterTest {

    private static final String ID = JornadaFixture.ID;

    @Mock
    private JornadaMongoRepository repository;

    @InjectMocks
    private JornadaPersistenceAdapter adapter;

    private final JornadaDocument document = JornadaDocument.fromDomain(JornadaFixture.jornadaSalva());

    @Test
    void buscarPaginadoDeveOrdenarPorDescricao() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("descricao"));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Jornada> resultado = adapter.buscarPaginado(2, 1);

        assertThat(resultado.conteudo()).containsExactly(JornadaFixture.jornadaSalva());
        assertThat(resultado.totalPaginas()).isEqualTo(2);
        assertThat(resultado.totalElementos()).isEqualTo(3L);
    }

    @Test
    void buscasDevemConverterDocumento() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findByDescricaoNormalizada("comercial 44h")).thenReturn(Optional.of(document));

        assertThat(adapter.buscarPorId(ID)).contains(JornadaFixture.jornadaSalva());
        assertThat(adapter.buscarPorDescricao(" COMERCIAL 44H ")).contains(JornadaFixture.jornadaSalva());
    }

    @Test
    void existePorDescricaoDeveIgnorarIdQuandoInformado() {
        when(repository.existsByDescricaoNormalizada("comercial 44h")).thenReturn(true);
        when(repository.existsByDescricaoNormalizadaAndIdNot("comercial 44h", ID)).thenReturn(false);

        assertThat(adapter.existePorDescricao("Comercial 44h", null)).isTrue();
        assertThat(adapter.existePorDescricao("Comercial 44h", ID)).isFalse();
    }

    @Test
    void salvarEAtualizarDevemPersistir() {
        when(repository.save(any(JornadaDocument.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter.salvar(JornadaFixture.jornadaNova()).descricao()).isEqualTo(JornadaFixture.DESCRICAO);
        Jornada atualizada = adapter.atualizar(ID, JornadaFixture.jornadaSalva().mesclar(new Jornada("Nova", 3, null)));

        assertThat(atualizada.descricao()).isEqualTo("Nova");
        assertThat(atualizada.toleranciaMinutos()).isEqualTo(3);
        ArgumentCaptor<JornadaDocument> captor = ArgumentCaptor.forClass(JornadaDocument.class);
        verify(repository, org.mockito.Mockito.times(2)).save(captor.capture());
        assertThat(captor.getValue().descricaoNormalizada()).isEqualTo("nova");
    }

    @Test
    void atualizarEDeletarDevemLancarQuandoNaoExiste() {
        when(repository.findById("x")).thenReturn(Optional.empty());
        when(repository.existsById("x")).thenReturn(false);

        assertThatThrownBy(() -> adapter.atualizar("x", JornadaFixture.jornadaNova()))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Jornada não encontrada: x");
        assertThatThrownBy(() -> adapter.deletar("x"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Jornada não encontrada: x");
        verify(repository, never()).deleteById("x");
    }

    @Test
    void deletarDeveRemoverQuandoExiste() {
        when(repository.existsById(ID)).thenReturn(true);

        adapter.deletar(ID);

        verify(repository).deleteById(ID);
    }
}
