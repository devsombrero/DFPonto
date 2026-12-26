package br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento.AfastamentoDocument;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento.AfastamentoMongoRepository;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.afastamento.AfastamentoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.referencia.ReferenciaDocument;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.referencia.ReferenciaMongoRepository;
import br.com.devsombrero.dfponto.srv.afastamento.adapter.out.persistence.referencia.ReferenciaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoAfastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.afastamento.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Afastamento;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.afastamento.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.afastamento.support.AfastamentoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AfastamentoPersistenceAdapterTest {

    private static final String ID = AfastamentoFixture.ID;

    @Mock
    private AfastamentoMongoRepository repository;

    @Mock
    private ReferenciaMongoRepository referenciaRepository;

    private final AfastamentoDocument document = AfastamentoDocument.fromDomain(AfastamentoFixture.afastamentoSalvo());

    private AfastamentoPersistenceAdapter adapter() {
        return new AfastamentoPersistenceAdapter(repository);
    }

    @Test
    void buscarPaginadoDeveOrdenarPorInicio() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("dataInicio").descending().and(Sort.by("id")));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Afastamento> resultado = adapter().buscarPaginado(2, 1);

        assertThat(resultado).isEqualTo(new Paginado<>(List.of(AfastamentoFixture.afastamentoSalvo()), 1, 2, 2, 3L));
    }

    @Test
    void buscasDevemConverterDocumentos() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findByVinculoIdOrderByDataInicioDesc(AfastamentoFixture.VINCULO_ID)).thenReturn(List.of(document));

        assertThat(adapter().buscarPorId(ID)).contains(AfastamentoFixture.afastamentoSalvo());
        assertThat(adapter().buscarPorVinculoId(AfastamentoFixture.VINCULO_ID)).containsExactly(AfastamentoFixture.afastamentoSalvo());
    }

    @Test
    void salvarEAtualizarDevemPersistir() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter().salvar(AfastamentoFixture.afastamentoSalvo())).isEqualTo(AfastamentoFixture.afastamentoSalvo());
        assertThat(adapter().atualizar(ID, AfastamentoFixture.afastamento(null, TipoAfastamento.OUTROS, AfastamentoFixture.INICIO, AfastamentoFixture.INICIO)).dataFim())
                .isEqualTo(AfastamentoFixture.INICIO);
    }

    @Test
    void atualizarInexistenteDeveLancar404() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter().atualizar(ID, AfastamentoFixture.afastamentoSalvo()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Afastamento não encontrado: " + ID);
    }

    @Test
    void referenciasDevemUsarChaveComposta() {
        ReferenciaPersistenceAdapter referencias = new ReferenciaPersistenceAdapter(referenciaRepository);
        Referencia referencia = new Referencia(TipoReferencia.VINCULO, "1", "MAT-1", true);
        when(referenciaRepository.findById("VINCULO:1"))
                .thenReturn(Optional.of(ReferenciaDocument.fromDomain(referencia)));

        assertThat(referencias.buscar(TipoReferencia.VINCULO, "1")).contains(referencia);
        referencias.salvar(referencia);
        referencias.remover(TipoReferencia.VINCULO, "1");
        verify(referenciaRepository).save(ReferenciaDocument.fromDomain(referencia));
        verify(referenciaRepository).deleteById("VINCULO:1");
    }
}
