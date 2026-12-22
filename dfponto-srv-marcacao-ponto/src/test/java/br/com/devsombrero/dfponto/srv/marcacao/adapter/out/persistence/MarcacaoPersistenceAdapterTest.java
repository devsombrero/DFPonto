package br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao.MarcacaoDocument;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao.MarcacaoMongoRepository;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.marcacao.MarcacaoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo.VinculoReplicaDocument;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo.VinculoReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.marcacao.adapter.out.persistence.vinculo.VinculoReplicaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.marcacao.domain.enumerator.StatusMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.exception.EntidadeNotFoundException;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Marcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarcacaoPersistenceAdapterTest {

    private static final String ID = MarcacaoFixture.ID;
    private static final String VINCULO = MarcacaoFixture.VINCULO_ID;

    @Mock private MarcacaoMongoRepository repository;
    @Mock private VinculoReplicaMongoRepository vinculoRepository;

    private final MarcacaoDocument document = MarcacaoDocument.fromDomain(MarcacaoFixture.marcacaoSalva());

    private MarcacaoPersistenceAdapter adapter() {
        return new MarcacaoPersistenceAdapter(repository);
    }

    @Test
    void buscasDevemConverterDocumentos() {
        LocalDateTime inicio = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 2, 1, 0, 0);
        PageRequest pagina = PageRequest.of(0, 10, Sort.by("dataHora", "nsr").ascending());
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.buscarPorPeriodo(VINCULO, inicio, fim, pagina))
                .thenReturn(new PageImpl<>(List.of(document), pagina, 1));
        when(repository.existsByVinculoIdAndDataHoraAndStatus(VINCULO, inicio, StatusMarcacao.VALIDA)).thenReturn(true);

        assertThat(adapter().buscarPorId(ID)).contains(MarcacaoFixture.marcacaoSalva());
        Paginado<Marcacao> resultado = adapter().buscarPorPeriodo(VINCULO, inicio, fim, 10, 0);
        assertThat(resultado.conteudo()).containsExactly(MarcacaoFixture.marcacaoSalva());
        assertThat(resultado.totalElementos()).isEqualTo(1L);
        assertThat(adapter().existeValidaNoMinuto(VINCULO, inicio)).isTrue();
    }

    @Test
    void ultimoNsrDeveSerZeroSemMarcacoes() {
        when(repository.findTopByVinculoIdOrderByNsrDesc(VINCULO)).thenReturn(Optional.of(document));
        when(repository.findTopByVinculoIdOrderByNsrDesc("outro")).thenReturn(Optional.empty());

        assertThat(adapter().ultimoNsr(VINCULO)).isEqualTo(1L);
        assertThat(adapter().ultimoNsr("outro")).isZero();
    }

    @Test
    void salvarEDesconsiderarDevemPersistir() {
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(repository.findById(ID)).thenReturn(Optional.of(document));
        when(repository.findById("x")).thenReturn(Optional.empty());

        assertThat(adapter().salvar(MarcacaoFixture.marcacaoSalva())).isEqualTo(MarcacaoFixture.marcacaoSalva());
        Marcacao alterada = new Marcacao(ID, "outro", LocalDateTime.now(), null, 9L,
                StatusMarcacao.DESCONSIDERADA, "x", "Duplicada", null);
        Marcacao desconsiderada = adapter().desconsiderar(ID, alterada);
        assertThat(desconsiderada).isEqualTo(MarcacaoFixture.marcacaoSalva().desconsiderada("Duplicada"));
        assertThatThrownBy(() -> adapter().desconsiderar("x", alterada))
                .isInstanceOf(EntidadeNotFoundException.class)
                .hasMessage("Marcação não encontrada: x");
    }

    @Test
    void replicaDeVinculoDeveSerSalvaBuscadaERemovida() {
        VinculoReplicaPersistenceAdapter replicas = new VinculoReplicaPersistenceAdapter(vinculoRepository);
        when(vinculoRepository.findById(VINCULO))
                .thenReturn(Optional.of(VinculoReplicaDocument.fromDomain(MarcacaoFixture.vinculoAtivo())));

        assertThat(replicas.buscar(VINCULO)).contains(MarcacaoFixture.vinculoAtivo());
        replicas.salvar(MarcacaoFixture.vinculoAtivo());
        replicas.remover(VINCULO);

        ArgumentCaptor<VinculoReplicaDocument> salvo = ArgumentCaptor.forClass(VinculoReplicaDocument.class);
        verify(vinculoRepository).save(salvo.capture());
        assertThat(salvo.getValue().dataAdmissao()).isEqualTo(MarcacaoFixture.ADMISSAO);
        verify(vinculoRepository).deleteById(VINCULO);
    }
}
