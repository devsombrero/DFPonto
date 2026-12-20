package br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.referencia.ReferenciaDocument;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.referencia.ReferenciaMongoRepository;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.referencia.ReferenciaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoDocument;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoMongoRepository;
import br.com.devsombrero.dfponto.srv.vinculo.adapter.out.persistence.vinculo.VinculoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.StatusVinculo;
import br.com.devsombrero.dfponto.srv.vinculo.domain.enumerator.TipoReferencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Referencia;
import br.com.devsombrero.dfponto.srv.vinculo.domain.model.Vinculo;
import br.com.devsombrero.dfponto.srv.vinculo.support.VinculoFixture;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VinculoPersistenceAdapterTest {

    private static final String ID = VinculoFixture.ID;
    private static final String EMP = VinculoFixture.EMPRESA_ID;
    private static final String TRAB = VinculoFixture.TRABALHADOR_ID;

    @Mock
    private VinculoMongoRepository repository;

    @Mock
    private ReferenciaMongoRepository referenciaRepository;

    private final VinculoDocument document = VinculoDocument.fromDomain(VinculoFixture.vinculoSalvo());

    private VinculoPersistenceAdapter adapter() {
        return new VinculoPersistenceAdapter(repository);
    }

    @Test
    void buscarPaginadoDeveOrdenarPorAdmissao() {
        Pageable pageable = PageRequest.of(1, 2, Sort.by("dataAdmissao").descending().and(Sort.by("id")));
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(document), pageable, 3));

        Paginado<Vinculo> resultado = adapter().buscarPaginado(2, 1);

        assertThat(resultado).isEqualTo(new Paginado<>(List.of(VinculoFixture.vinculoSalvo()), 1, 2, 2, 3L));
    }

    @Test
    void buscasDevemConverterDocumentos() {
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findByTrabalhadorIdOrderByDataAdmissaoDesc(TRAB)).thenReturn(List.of(document));

        assertThat(adapter().buscarPorId(ID)).contains(VinculoFixture.vinculoSalvo());
        assertThat(adapter().buscarPorTrabalhadorId(TRAB)).containsExactly(VinculoFixture.vinculoSalvo());
    }

    @Test
    void existeMatriculaDeveConsiderarIdIgnorado() {
        when(repository.existsByEmpresaIdAndMatricula(EMP, "M")).thenReturn(true);
        when(repository.existsByEmpresaIdAndMatriculaAndIdNot(EMP, "M", ID)).thenReturn(false);

        assertThat(adapter().existeMatricula(EMP, "M", null)).isTrue();
        assertThat(adapter().existeMatricula(EMP, "M", ID)).isFalse();
    }

    @Test
    void existeVinculoAtivoDeveConsiderarIdIgnorado() {
        when(repository.existsByTrabalhadorIdAndEmpresaIdAndStatus(TRAB, EMP, StatusVinculo.ATIVO)).thenReturn(true);
        when(repository.existsByTrabalhadorIdAndEmpresaIdAndStatusAndIdNot(TRAB, EMP, StatusVinculo.ATIVO, ID))
                .thenReturn(false);

        assertThat(adapter().existeVinculoAtivo(TRAB, EMP, null)).isTrue();
        assertThat(adapter().existeVinculoAtivo(TRAB, EMP, ID)).isFalse();
    }

    @Test
    void salvarEAtualizarDevemPersistir() {
        when(repository.save(any(VinculoDocument.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));

        assertThat(adapter().salvar(VinculoFixture.vinculoSalvo())).isEqualTo(VinculoFixture.vinculoSalvo());
        Vinculo atualizado = adapter().atualizar(ID, VinculoFixture.vinculoComStatus(StatusVinculo.AFASTADO));
        assertThat(atualizado.status()).isEqualTo(StatusVinculo.AFASTADO);
    }

    @Test
    void atualizarEDeletarInexistenteDevemLancar404() {
        when(repository.findById("x")).thenReturn(Optional.empty());
        when(repository.existsById("x")).thenReturn(false);

        assertThatThrownBy(() -> adapter().atualizar("x", VinculoFixture.vinculoSalvo()))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Vínculo não encontrado: x");
        assertThatThrownBy(() -> adapter().deletar("x"))
                .isInstanceOf(EntidadeNotFoundException.class).hasMessage("Vínculo não encontrado: x");
        verify(repository, never()).deleteById("x");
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
        Referencia referencia = new Referencia(TipoReferencia.EMPRESA, "1", "DF", true);
        when(referenciaRepository.findById("EMPRESA:1"))
                .thenReturn(Optional.of(ReferenciaDocument.fromDomain(referencia)));

        assertThat(referencias.buscar(TipoReferencia.EMPRESA, "1")).contains(referencia);
        referencias.salvar(referencia);
        referencias.remover(TipoReferencia.EMPRESA, "1");

        verify(referenciaRepository).save(ReferenciaDocument.fromDomain(referencia));
        verify(referenciaRepository).deleteById("EMPRESA:1");
    }
}
