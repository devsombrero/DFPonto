package br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento.LancamentoDocument;
import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento.LancamentoMongoRepository;
import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.lancamento.LancamentoPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.replica.VinculoReplicaDocument;
import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.replica.VinculoReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.bancohoras.adapter.out.persistence.replica.VinculoReplicaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.bancohoras.domain.model.Lancamento;
import br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.DATA;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.ID;
import static br.com.devsombrero.dfponto.srv.bancohoras.support.BancoHorasFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistenceAdaptersTest {

    @Mock private LancamentoMongoRepository lancamentos;
    @Mock private VinculoReplicaMongoRepository vinculos;

    @Test
    void lancamentoAdapterDeveConverterDocumentos() {
        Lancamento lancamento = BancoHorasFixture.manual();
        LancamentoDocument documento = LancamentoDocument.fromDomain(lancamento);
        LocalDate fim = DATA.plusDays(10);
        LancamentoPersistenceAdapter adapter = new LancamentoPersistenceAdapter(lancamentos);
        when(lancamentos.findById(ID)).thenReturn(Optional.of(documento));
        when(lancamentos.save(any())).thenReturn(documento);
        when(lancamentos.somarSaldo(VINCULO_ID)).thenReturn(90L);
        when(lancamentos.somarSaldoAntesDe(VINCULO_ID, DATA)).thenReturn(null);
        when(lancamentos.buscarPorPeriodo(VINCULO_ID, DATA, fim)).thenReturn(List.of(documento));

        assertThat(adapter.buscarPorId(ID)).contains(lancamento);
        assertThat(adapter.salvar(lancamento)).isEqualTo(lancamento);
        assertThat(adapter.saldo(VINCULO_ID)).isEqualTo(90);
        assertThat(adapter.saldoAntesDe(VINCULO_ID, DATA)).isZero();
        assertThat(adapter.buscarPorPeriodo(VINCULO_ID, DATA, fim)).containsExactly(lancamento);
        adapter.remover(ID);
        verify(lancamentos).deleteById(ID);
    }

    @Test
    void vinculoAdapterDeveConverterDocumentos() {
        VinculoReplicaPersistenceAdapter adapter = new VinculoReplicaPersistenceAdapter(vinculos);
        when(vinculos.findById(VINCULO_ID)).thenReturn(Optional.of(VinculoReplicaDocument.fromDomain(BancoHorasFixture.vinculo())));

        assertThat(adapter.buscar(VINCULO_ID)).contains(BancoHorasFixture.vinculo());
        adapter.salvar(BancoHorasFixture.vinculo());
        adapter.remover(VINCULO_ID);

        verify(vinculos).save(VinculoReplicaDocument.fromDomain(BancoHorasFixture.vinculo()));
        verify(vinculos).deleteById(VINCULO_ID);
    }
}
