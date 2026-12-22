package br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala.EscalaDocument;
import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala.EscalaMongoRepository;
import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.escala.EscalaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.referencia.ReferenciaDocument;
import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.referencia.ReferenciaMongoRepository;
import br.com.devsombrero.dfponto.srv.escala.adapter.out.persistence.referencia.ReferenciaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.escala.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.escala.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Escala;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.escala.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.escala.support.EscalaFixture;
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
class EscalaPersistenceAdapterTest {

    private static final String ID = EscalaFixture.ID;

    @Mock
    private EscalaMongoRepository repository;

    @Mock
    private ReferenciaMongoRepository referenciaRepository;

    private final EscalaDocument document = EscalaDocument.fromDomain(EscalaFixture.escalaSalva());

    private EscalaPersistenceAdapter adapter() {
        return new EscalaPersistenceAdapter(repository);
    }

    @Test
    void buscarPaginadoDeveOrdenarPorInicio() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("dataInicio").descending().and(Sort.by("id")));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Escala> resultado = adapter().buscarPaginado(2, 1);

        assertThat(resultado).isEqualTo(new Paginado<>(List.of(EscalaFixture.escalaSalva()), 1, 2, 2, 3L));
    }

    @Test
    void buscasDevemConverterDocumentos() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findByVinculoIdOrderByDataInicioDesc(EscalaFixture.VINCULO_ID)).thenReturn(List.of(document));

        assertThat(adapter().buscarPorId(ID)).contains(EscalaFixture.escalaSalva());
        assertThat(adapter().buscarPorVinculoId(EscalaFixture.VINCULO_ID)).containsExactly(EscalaFixture.escalaSalva());
    }

    @Test
    void salvarEAtualizarDevemPersistir() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter().salvar(EscalaFixture.escalaSalva())).isEqualTo(EscalaFixture.escalaSalva());
        assertThat(adapter().atualizar(ID, EscalaFixture.escala(null, EscalaFixture.INICIO, EscalaFixture.INICIO)).dataFim())
                .isEqualTo(EscalaFixture.INICIO);
    }

    @Test
    void atualizarEDeletarInexistenteDevemLancar404() {
        when(repository.findById(ID)).thenReturn(Optional.empty());
        when(repository.existsById(ID)).thenReturn(false);

        assertThatThrownBy(() -> adapter().atualizar(ID, EscalaFixture.escalaSalva()))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Escala não encontrada: " + ID);
        assertThatThrownBy(() -> adapter().deletar(ID))
                .isInstanceOf(EntidadeNotFoundException.class);
    }

    @Test
    void deletarDeveRemover() {
        when(repository.existsById(ID)).thenReturn(true);
        adapter().deletar(ID);
        verify(repository).deleteById(ID);
    }

    @Test
    void referenciasDevemUsarChaveComposta() {
        ReferenciaPersistenceAdapter referencias = new ReferenciaPersistenceAdapter(referenciaRepository);
        Referencia referencia = new Referencia(TipoReferencia.JORNADA, "1", "Comercial", true);
        when(referenciaRepository.findById("JORNADA:1"))
                .thenReturn(Optional.of(ReferenciaDocument.fromDomain(referencia)));

        assertThat(referencias.buscar(TipoReferencia.JORNADA, "1")).contains(referencia);
        referencias.salvar(referencia);
        referencias.remover(TipoReferencia.JORNADA, "1");
        verify(referenciaRepository).save(ReferenciaDocument.fromDomain(referencia));
        verify(referenciaRepository).deleteById("JORNADA:1");
    }
}
