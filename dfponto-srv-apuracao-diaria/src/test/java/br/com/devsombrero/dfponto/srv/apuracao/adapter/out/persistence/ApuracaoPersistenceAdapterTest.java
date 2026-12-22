package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao.ApuracaoDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao.ApuracaoMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.apuracao.ApuracaoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.ApuracaoDiaria;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.HOJE;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApuracaoPersistenceAdapterTest {

    @Mock private ApuracaoMongoRepository repository;

    private final ApuracaoDiaria apuracao = ApuracaoFixture.apuracao();
    private final ApuracaoDocument document = ApuracaoDocument.fromDomain(apuracao);

    @Test
    void deveBuscarESalvarConvertendoDocumentos() {
        PageRequest pagina = PageRequest.of(0, 10, Sort.by("data").ascending());
        when(repository.findById(ApuracaoFixture.ID)).thenReturn(Optional.of(document));
        when(repository.findByVinculoIdAndData(VINCULO_ID, DATA)).thenReturn(Optional.of(document));
        when(repository.buscarPorPeriodo(VINCULO_ID, DATA, HOJE, pagina)).thenReturn(new PageImpl<>(List.of(document), pagina, 1));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        ApuracaoPersistenceAdapter adapter = new ApuracaoPersistenceAdapter(repository);

        assertThat(adapter.buscarPorId(ApuracaoFixture.ID)).contains(apuracao);
        assertThat(adapter.buscarPorVinculoEData(VINCULO_ID, DATA)).contains(apuracao);
        Paginado<ApuracaoDiaria> resultado = adapter.buscarPorPeriodo(VINCULO_ID, DATA, HOJE, 10, 0);
        assertThat(resultado.conteudo()).containsExactly(apuracao);
        assertThat(resultado.totalElementos()).isEqualTo(1L);
        assertThat(adapter.salvar(apuracao)).isEqualTo(apuracao);
        adapter.remover(ApuracaoFixture.ID);
        verify(repository).deleteById(ApuracaoFixture.ID);
    }
}
