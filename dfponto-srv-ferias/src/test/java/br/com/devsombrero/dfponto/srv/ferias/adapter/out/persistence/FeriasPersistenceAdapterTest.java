package br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias.FeriasDocument;
import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias.FeriasMongoRepository;
import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.ferias.FeriasPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.referencia.ReferenciaDocument;
import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.referencia.ReferenciaMongoRepository;
import br.com.devsombrero.dfponto.srv.ferias.adapter.out.persistence.referencia.ReferenciaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.ferias.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.ferias.support.FeriasFixture;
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
class FeriasPersistenceAdapterTest {

    private static final String ID = FeriasFixture.ID;

    @Mock
    private FeriasMongoRepository repository;

    @Mock
    private ReferenciaMongoRepository referenciaRepository;

    private final FeriasDocument document = FeriasDocument.fromDomain(FeriasFixture.feriasSalvas());

    private FeriasPersistenceAdapter adapter() {
        return new FeriasPersistenceAdapter(repository);
    }

    @Test
    void buscarPaginadoDeveOrdenarPorInicio() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("dataInicio").descending().and(Sort.by("id")));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Ferias> resultado = adapter().buscarPaginado(2, 1);

        assertThat(resultado).isEqualTo(new Paginado<>(List.of(FeriasFixture.feriasSalvas()), 1, 2, 2, 3L));
    }

    @Test
    void buscasDevemConverterDocumentos() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findByVinculoIdOrderByDataInicioDesc(FeriasFixture.VINCULO_ID)).thenReturn(List.of(document));

        assertThat(adapter().buscarPorId(ID)).contains(FeriasFixture.feriasSalvas());
        assertThat(adapter().buscarPorVinculoId(FeriasFixture.VINCULO_ID)).containsExactly(FeriasFixture.feriasSalvas());
    }

    @Test
    void salvarEAtualizarDevemPersistir() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter().salvar(FeriasFixture.feriasSalvas())).isEqualTo(FeriasFixture.feriasSalvas());
        assertThat(adapter().atualizar(ID, FeriasFixture.ferias(null, FeriasFixture.INICIO, 5, 0)).dias())
                .isEqualTo(5);
    }

    @Test
    void atualizarInexistenteDeveLancar404() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> adapter().atualizar(ID, FeriasFixture.feriasSalvas()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Férias não encontradas: " + ID);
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
