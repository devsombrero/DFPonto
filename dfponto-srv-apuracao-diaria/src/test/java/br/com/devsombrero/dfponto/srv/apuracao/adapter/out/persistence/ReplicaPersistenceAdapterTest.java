package br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence;

import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.EscalaReplicaDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.EscalaReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.JornadaReplicaDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.JornadaReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.MarcacaoReplicaDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.MarcacaoReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.PeriodoReplicaDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.PeriodoReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.ReplicaPersistenceAdapter;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.VinculoReplicaDocument;
import br.com.devsombrero.dfponto.srv.apuracao.adapter.out.persistence.replica.VinculoReplicaMongoRepository;
import br.com.devsombrero.dfponto.srv.apuracao.domain.enumerator.TipoPeriodo;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.EscalaReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.MarcacaoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.domain.model.PeriodoReplica;
import br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.DATA;
import static br.com.devsombrero.dfponto.srv.apuracao.support.ApuracaoFixture.VINCULO_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReplicaPersistenceAdapterTest {

    @Mock private VinculoReplicaMongoRepository vinculos;
    @Mock private JornadaReplicaMongoRepository jornadas;
    @Mock private EscalaReplicaMongoRepository escalas;
    @Mock private MarcacaoReplicaMongoRepository marcacoes;
    @Mock private PeriodoReplicaMongoRepository periodos;

    private ReplicaPersistenceAdapter adapter() {
        return new ReplicaPersistenceAdapter(vinculos, jornadas, escalas, marcacoes, periodos);
    }

    @Test
    void vinculoEJornadaDevemSerSalvosBuscadosERemovidos() {
        when(vinculos.findById(VINCULO_ID)).thenReturn(Optional.of(VinculoReplicaDocument.fromDomain(ApuracaoFixture.vinculo())));
        when(jornadas.findById("j")).thenReturn(Optional.of(JornadaReplicaDocument.fromDomain(ApuracaoFixture.jornada())));

        assertThat(adapter().buscarVinculo(VINCULO_ID)).contains(ApuracaoFixture.vinculo());
        when(vinculos.findAll()).thenReturn(List.of(VinculoReplicaDocument.fromDomain(ApuracaoFixture.vinculo())));
        assertThat(adapter().listarVinculos()).containsExactly(VINCULO_ID);
        assertThat(adapter().buscarJornada("j")).contains(ApuracaoFixture.jornada());
        adapter().salvarVinculo(ApuracaoFixture.vinculo());
        adapter().removerVinculo("v");
        adapter().salvarJornada(ApuracaoFixture.jornada());
        adapter().removerJornada("j");

        verify(vinculos).save(VinculoReplicaDocument.fromDomain(ApuracaoFixture.vinculo()));
        verify(vinculos).deleteById("v");
        verify(jornadas).save(JornadaReplicaDocument.fromDomain(ApuracaoFixture.jornada()));
        verify(jornadas).deleteById("j");
    }

    @Test
    void escalaVigenteDeveRespeitarDataFim() {
        EscalaReplica encerrada = new EscalaReplica("e", VINCULO_ID, "j", DATA.minusDays(5), DATA.minusDays(1));
        when(escalas.findById("e")).thenReturn(Optional.of(EscalaReplicaDocument.fromDomain(encerrada)));
        when(escalas.findFirstByVinculoIdAndDataInicioLessThanEqualOrderByDataInicioDesc(VINCULO_ID, DATA))
                .thenReturn(Optional.of(EscalaReplicaDocument.fromDomain(encerrada)));
        when(escalas.findFirstByVinculoIdAndDataInicioLessThanEqualOrderByDataInicioDesc(VINCULO_ID, DATA.minusDays(2)))
                .thenReturn(Optional.of(EscalaReplicaDocument.fromDomain(encerrada)));

        assertThat(adapter().buscarEscala("e")).contains(encerrada);
        assertThat(adapter().buscarEscalaVigente(VINCULO_ID, DATA)).isEmpty();
        assertThat(adapter().buscarEscalaVigente(VINCULO_ID, DATA.minusDays(2))).contains(encerrada);
        when(escalas.findByVinculoId(VINCULO_ID)).thenReturn(List.of(EscalaReplicaDocument.fromDomain(encerrada)));
        when(escalas.findByJornadaId("j")).thenReturn(List.of(EscalaReplicaDocument.fromDomain(encerrada)));
        assertThat(adapter().buscarEscalasDoVinculo(VINCULO_ID)).containsExactly(encerrada);
        assertThat(adapter().buscarEscalasDaJornada("j")).containsExactly(encerrada);
        adapter().salvarEscala(encerrada);
        adapter().removerEscala("e");

        verify(escalas).save(EscalaReplicaDocument.fromDomain(encerrada));
        verify(escalas).deleteById("e");
    }

    @Test
    void marcacoesDevemSerBuscadasPorDia() {
        MarcacaoReplica marcacao = new MarcacaoReplica("m", VINCULO_ID, DATA.atTime(8, 0));
        when(marcacoes.buscarNoIntervalo(
                VINCULO_ID, DATA.atStartOfDay(), LocalDateTime.of(2026, 1, 13, 0, 0)))
                .thenReturn(List.of(MarcacaoReplicaDocument.fromDomain(marcacao)));

        assertThat(adapter().buscarMarcacoes(VINCULO_ID, DATA)).containsExactlyElementsOf(ApuracaoFixture.horarios("08:00"));
        adapter().salvarMarcacao(marcacao);
        adapter().removerMarcacao("m");

        verify(marcacoes).save(MarcacaoReplicaDocument.fromDomain(marcacao));
        verify(marcacoes).deleteById("m");
    }

    @Test
    void periodosDevemSerSalvosConsultadosERemovidos() {
        PeriodoReplica periodo = new PeriodoReplica("p", VINCULO_ID, TipoPeriodo.FERIAS, DATA, LocalDate.of(2026, 1, 31));
        when(periodos.findById("p")).thenReturn(Optional.of(PeriodoReplicaDocument.fromDomain(periodo)));
        when(periodos.existeCobrindo(VINCULO_ID, TipoPeriodo.FERIAS, DATA)).thenReturn(true);

        assertThat(adapter().buscarPeriodo("p")).contains(periodo);
        assertThat(adapter().existePeriodo(VINCULO_ID, TipoPeriodo.FERIAS, DATA)).isTrue();
        adapter().salvarPeriodo(periodo);
        adapter().removerPeriodo("p");

        verify(periodos).save(PeriodoReplicaDocument.fromDomain(periodo));
        verify(periodos).deleteById("p");
    }
}
