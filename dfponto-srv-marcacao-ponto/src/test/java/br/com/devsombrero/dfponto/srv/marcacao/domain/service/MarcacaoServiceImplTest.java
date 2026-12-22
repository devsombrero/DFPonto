package br.com.devsombrero.dfponto.srv.marcacao.domain.service;

import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.BuscarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.DesconsiderarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.application.port.in.marcacao.RegistrarMarcacaoInputPort;
import br.com.devsombrero.dfponto.srv.marcacao.domain.dto.RetornoMarcacao;
import br.com.devsombrero.dfponto.srv.marcacao.domain.model.Paginado;
import br.com.devsombrero.dfponto.srv.marcacao.support.MarcacaoFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MarcacaoServiceImplTest {

    @Mock private RegistrarMarcacaoInputPort registrar;
    @Mock private BuscarMarcacaoInputPort buscar;
    @Mock private DesconsiderarMarcacaoInputPort desconsiderar;

    @Test
    void deveDelegarParaOsCasosDeUso() {
        MarcacaoServiceImpl service = new MarcacaoServiceImpl(registrar, buscar, desconsiderar);
        RetornoMarcacao retorno = MarcacaoFixture.retornoMarcacao();
        Paginado<RetornoMarcacao> pagina = new Paginado<>(List.of(retorno), 0, 10, 1, 1L);
        LocalDate dia = LocalDate.of(2026, 1, 10);
        when(registrar.registrar(MarcacaoFixture.marcacaoNova())).thenReturn(retorno);
        when(buscar.buscarPorId(MarcacaoFixture.ID)).thenReturn(retorno);
        when(buscar.buscarPorVinculo("v", dia, dia, 10, 0)).thenReturn(pagina);
        when(desconsiderar.desconsiderar(MarcacaoFixture.ID, "Motivo")).thenReturn(retorno);

        assertThat(service.registrar(MarcacaoFixture.marcacaoNova())).isEqualTo(retorno);
        assertThat(service.buscarPorId(MarcacaoFixture.ID)).isEqualTo(retorno);
        assertThat(service.buscarPorVinculo("v", dia, dia, 10, 0)).isEqualTo(pagina);
        assertThat(service.desconsiderar(MarcacaoFixture.ID, "Motivo")).isEqualTo(retorno);
    }
}
